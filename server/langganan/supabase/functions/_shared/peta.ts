// Menerjemahkan jawaban Google Play menjadi paket Kloply. Tanpa jaringan, supaya bisa diuji sendiri.
// Bentuknya: https://developers.google.com/android-publisher/api-ref/rest/v3/purchases.subscriptionsv2 (dibuka 26 Des 2026).

/** ID produk di Play Console. [D] Netral bahasa, menurut AGENTS.md §2. */
export const PAKET: Record<string, 'pro' | 'usaha'> = { kloply_pro: 'pro', kloply_business: 'usaha' };
const TINGKAT = { pro: 1, usaha: 2 };

export type Keadaan = 'aktif' | 'tenggang' | 'berhenti' | 'ditahan' | 'jeda' | 'tertunda' | 'habis';
const KEADAAN: Record<string, Keadaan> = {
  SUBSCRIPTION_STATE_ACTIVE: 'aktif',
  SUBSCRIPTION_STATE_IN_GRACE_PERIOD: 'tenggang', // expiryTime sudah diundur Google sampai akhir masa tenggang
  SUBSCRIPTION_STATE_CANCELED: 'berhenti', // tetap berhak sampai expiryTime
  SUBSCRIPTION_STATE_ON_HOLD: 'ditahan',
  SUBSCRIPTION_STATE_PAUSED: 'jeda',
  SUBSCRIPTION_STATE_PENDING: 'tertunda',
  SUBSCRIPTION_STATE_PENDING_PURCHASE_CANCELED: 'habis',
  SUBSCRIPTION_STATE_EXPIRED: 'habis',
};

interface Pengenal {
  obfuscatedExternalAccountId?: string;
  obfuscatedExternalProfileId?: string;
}

/** Hanya kolom yang dipakai. Google boleh menambah kolom baru kapan saja. */
export interface Pembelian {
  subscriptionState?: string;
  acknowledgementState?: string;
  linkedPurchaseToken?: string;
  externalAccountIdentifiers?: Pengenal;
  outOfAppPurchaseContext?: { expiredPurchaseToken?: string; expiredExternalAccountIdentifiers?: Pengenal };
  lineItems?: { productId?: string; expiryTime?: string; offerDetails?: { basePlanId?: string } }[];
}

export interface Hasil {
  produk: string;
  paketDasar: string | null;
  paket: 'pro' | 'usaha';
  keadaan: Keadaan;
  berakhir: string | null;
  /** Tanda akun dan id usaha yang dititipkan aplikasi saat membeli. */
  akun: string | null;
  usaha: string | null;
  /** Token yang digantikan pembelian ini. */
  tokenLama: string[];
  perluDiakui: boolean;
}

/** Null bila tidak ada produk Kloply di dalamnya. Keadaan yang belum dikenal menjadi galat, supaya langganan tidak diputus diam-diam. */
export function petakan(p: Pembelian, kini: Date): Hasil | null {
  const keadaan = KEADAAN[p.subscriptionState ?? ''];
  if (!keadaan) throw new Error(`keadaan langganan belum dikenal: ${p.subscriptionState}`);
  const waktu = (t?: string) => (t ? Date.parse(t) : 0);
  const hidup = (t?: string) => waktu(t) > kini.getTime();
  // Saat berganti paket bisa ada dua butir: yang masih berlaku didahulukan, lalu yang lebih tinggi, lalu yang berakhir paling akhir.
  const [butir] = (p.lineItems ?? []).filter((b) => b.productId && Object.hasOwn(PAKET, b.productId)).sort((a, b) =>
    Number(hidup(b.expiryTime)) - Number(hidup(a.expiryTime)) ||
    TINGKAT[PAKET[b.productId!]] - TINGKAT[PAKET[a.productId!]] ||
    waktu(b.expiryTime) - waktu(a.expiryTime)
  );
  if (!butir) return null;
  const luar = p.outOfAppPurchaseContext;
  const pengenal = p.externalAccountIdentifiers?.obfuscatedExternalAccountId ? p.externalAccountIdentifiers : luar?.expiredExternalAccountIdentifiers;
  return {
    produk: butir.productId!,
    paketDasar: butir.offerDetails?.basePlanId ?? null,
    paket: PAKET[butir.productId!],
    keadaan,
    berakhir: butir.expiryTime ?? null,
    akun: pengenal?.obfuscatedExternalAccountId ?? null,
    usaha: pengenal?.obfuscatedExternalProfileId ?? null,
    tokenLama: [p.linkedPurchaseToken, luar?.expiredPurchaseToken].filter((t): t is string => !!t),
    perluDiakui: p.acknowledgementState === 'ACKNOWLEDGEMENT_STATE_PENDING' && ['aktif', 'tenggang', 'berhenti'].includes(keadaan),
  };
}
