package app.kloply

import android.app.Activity
import android.content.Context
import app.kloply.mesin.StatusLangganan
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams.SubscriptionProductReplacementParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import java.time.Instant
import kotlin.coroutines.resume
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

fun tokoPlay(konteks: Context): Toko? = TokoPlay(konteks.applicationContext)

/** Google Play Billing 9 (https://developer.android.com/google/play/billing/integrate, dibuka 26 Des 2026). */
private class TokoPlay(konteks: Context) : Toko, PurchasesUpdatedListener {
    private val klien = BillingClient.newBuilder(konteks)
        .setListener(this)
        // Pembayaran yang baru masuk belakangan, misalnya tunai. Isinya belum dibuka sampai uangnya diterima.
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()
    private val menyambung = Mutex()

    /** Jawaban jendela bayar yang sedang terbuka. */
    private var menunggu: CompletableDeferred<HasilBeli>? = null

    private suspend fun siap(): Boolean = menyambung.withLock {
        klien.isReady || suspendCancellableCoroutine { k ->
            klien.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(hasil: BillingResult) {
                    if (k.isActive) k.resume(hasil.beres)
                }

                // Disambungkan lagi sendiri oleh pustakanya.
                override fun onBillingServiceDisconnected() = Unit
            })
        }
    }

    /** Tidak pernah disimpan: penawaran yang lama membuat jendela bayarnya gagal. */
    private suspend fun rincian(): List<ProductDetails>? {
        if (!siap()) return null
        val minta = QueryProductDetailsParams.newBuilder().setProductList(
            PRODUK.keys.map { QueryProductDetailsParams.Product.newBuilder().setProductId(it).setProductType(ProductType.SUBS).build() },
        ).build()
        return suspendCancellableCoroutine { k ->
            klien.queryProductDetailsAsync(minta) { hasil, isi -> if (k.isActive) k.resume(isi.productDetailsList.takeIf { hasil.beres }) }
        }
    }

    /** Paket dasar saja: masa coba diberikan aplikasi tanpa kartu, bukan lewat penawaran Google Play. */
    private fun dasar(d: ProductDetails): List<Pair<Penawaran, String>> {
        val paket = PRODUK[d.productId] ?: return emptyList()
        return d.subscriptionOfferDetails.orEmpty().filter { it.offerId == null }.mapNotNull { o ->
            val harga = o.pricingPhases.pricingPhaseList.lastOrNull() ?: return@mapNotNull null
            val tahunan = when (harga.billingPeriod) { "P1M" -> false; "P1Y" -> true; else -> return@mapNotNull null }
            Penawaran(paket, tahunan, harga.formattedPrice, harga.priceAmountMicros) to o.offerToken
        }
    }

    override suspend fun penawaran(): List<Penawaran>? = rincian()?.flatMap(::dasar)?.map { it.first }

    override suspend fun pembelian(): List<Pembelian>? {
        if (!siap()) return null
        val minta = QueryPurchasesParams.newBuilder().setProductType(ProductType.SUBS).includeSuspendedSubscriptions(true).build()
        return suspendCancellableCoroutine { k ->
            klien.queryPurchasesAsync(minta) { hasil, isi -> if (k.isActive) k.resume(if (hasil.beres) isi.mapNotNull(::baca) else null) }
        }
    }

    private fun baca(p: Purchase): Pembelian? {
        val produk = p.productsList.firstOrNull { it.productId in PRODUK } ?: return null
        val status = when {
            p.purchaseState == Purchase.PurchaseState.PENDING -> StatusLangganan.TERTUNDA
            p.purchaseState != Purchase.PurchaseState.PURCHASED -> return null
            p.isSuspended -> StatusLangganan.DITAHAN
            produk.isAutoRenewing ?: p.isAutoRenewing -> StatusLangganan.AKTIF
            else -> StatusLangganan.BERHENTI
        }
        return Pembelian(p.purchaseToken, PRODUK.getValue(produk.productId), status, p.isAcknowledged, Instant.ofEpochMilli(p.purchaseTime))
    }

    override suspend fun beli(layar: Activity, p: Penawaran, untuk: Identitas?, lama: Pembelian?): HasilBeli {
        val semua = rincian() ?: return HasilBeli.SAMBUNGAN
        val (d, token) = semua.firstNotNullOfOrNull { d -> dasar(d).find { it.first.paket == p.paket && it.first.tahunan == p.tahunan }?.let { d to it.second } }
            ?: return HasilBeli.TIDAK_ADA
        val produk = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).setOfferToken(token)
        val isi = BillingFlowParams.newBuilder()
        if (untuk != null) isi.setObfuscatedAccountId(untuk.akun).setObfuscatedProfileId(untuk.usaha)
        if (lama != null) {
            produk.setSubscriptionProductReplacementParams(
                SubscriptionProductReplacementParams.newBuilder().setOldProductId(PRODUK.entries.first { it.value == lama.paket }.key).setReplacementMode(
                    when {
                        // Naik paket: langsung terbuka, selisih harganya ditagih untuk sisa masanya.
                        p.paket > lama.paket -> SubscriptionProductReplacementParams.ReplacementMode.CHARGE_PRORATED_PRICE
                        // Turun paket: yang sudah dibayar dipakai sampai habis.
                        p.paket < lama.paket -> SubscriptionProductReplacementParams.ReplacementMode.DEFERRED
                        // Bulanan ke tahunan atau sebaliknya: harga barunya ditagih di tanggal perpanjangan.
                        else -> SubscriptionProductReplacementParams.ReplacementMode.WITHOUT_PRORATION
                    },
                ).build(),
            )
            isi.setSubscriptionUpdateParams(BillingFlowParams.SubscriptionUpdateParams.newBuilder().setOldPurchaseToken(lama.token).build())
        }
        val tunggu = CompletableDeferred<HasilBeli>()
        menunggu = tunggu
        val buka = klien.launchBillingFlow(layar, isi.setProductDetailsParamsList(listOf(produk.build())).build())
        return if (buka.beres) tunggu.await() else sebab(buka)
    }

    override fun onPurchasesUpdated(hasil: BillingResult, isi: MutableList<Purchase>?) {
        val jadi = when {
            !hasil.beres -> sebab(hasil)
            isi.orEmpty().any { it.purchaseState == Purchase.PurchaseState.PENDING } -> HasilBeli.MENUNGGU
            else -> HasilBeli.BERHASIL
        }
        menunggu?.complete(jadi)
        menunggu = null
    }

    override suspend fun akui(p: Pembelian): Boolean {
        if (!siap()) return false
        val minta = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.token).build()
        return suspendCancellableCoroutine { k -> klien.acknowledgePurchase(minta) { hasil -> if (k.isActive) k.resume(hasil.beres) } }
    }

    private val BillingResult.beres get() = responseCode == BillingResponseCode.OK

    private fun sebab(h: BillingResult) = when (h.responseCode) {
        BillingResponseCode.USER_CANCELED -> HasilBeli.BATAL
        BillingResponseCode.ITEM_ALREADY_OWNED -> HasilBeli.SUDAH_PUNYA
        BillingResponseCode.SERVICE_DISCONNECTED, BillingResponseCode.SERVICE_UNAVAILABLE, BillingResponseCode.NETWORK_ERROR -> HasilBeli.SAMBUNGAN
        BillingResponseCode.BILLING_UNAVAILABLE, BillingResponseCode.FEATURE_NOT_SUPPORTED, BillingResponseCode.ITEM_UNAVAILABLE -> HasilBeli.TIDAK_ADA
        else -> HasilBeli.GAGAL
    }
}
