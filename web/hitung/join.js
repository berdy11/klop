// Undangan kepala cabang (aplikasi: Undangan.kt). Kodenya dibaca dari bagian setelah # dan hanya diteruskan ke aplikasi:
// halaman ini tidak menghubungi server mana pun dan tidak menyimpan apa pun.

import { bahasaDari } from './bahasa-hitung.js';

// Nama tombolnya di aplikasi: kenal_undangan di strings.xml tiap bahasa. Selain Indonesia dan Inggris diterjemahkan AI dan belum dicek penutur asli.
const TEKS = {
  id: {
    judul: 'Undangan cabang · Kloply', awal: 'Kamu diajak jadi kepala cabang',
    isi: 'Buka undangannya di aplikasi Kloply. Kamu bisa melihat siapa yang mengajak sebelum menerimanya.',
    buka: 'Buka di Kloply', salin: 'Salin kode', disalin: 'Kode disalin', gagalSalin: 'Belum tersalin. Tahan kodenya untuk menyalin sendiri.',
    belum: 'Belum ada Kloply di HP ini?', belumIsi: 'Pasang Kloply, lalu buka link ini lagi. Atau salin kodenya, dan di layar pertama Kloply pilih “Punya undangan cabang?”.',
    kode: 'Kode undangan', batas: 'Berlaku 3 hari sejak dibuat, untuk satu orang. Jangan teruskan ke orang lain.',
    diam: 'Tidak terbuka? Kloply mungkin belum terpasang di HP ini.',
    lain: 'Kloply baru ada untuk HP Android. Buka link ini dari HP Android-mu.',
    rusak: 'Link undangannya terpotong', rusakIsi: 'Buka lagi dari pesan aslinya, atau minta pemilik usaha mengirim ulang.',
  },
  en: {
    judul: 'Branch invitation · Kloply', awal: 'You’re invited to run a branch',
    isi: 'Open the invitation in the Kloply app. You’ll see who invited you before you accept.',
    buka: 'Open in Kloply', salin: 'Copy code', disalin: 'Code copied', gagalSalin: 'Not copied. Press and hold the code to copy it yourself.',
    belum: 'Don’t have Kloply on this phone?', belumIsi: 'Install Kloply, then open this link again. Or copy the code and choose “Have a branch invitation?” on Kloply’s first screen.',
    kode: 'Invitation code', batas: 'Valid for 3 days from when it was made, for one person. Don’t forward it.',
    diam: 'Didn’t open? Kloply may not be installed on this phone.',
    lain: 'Kloply is only available for Android phones. Open this link on your Android phone.',
    rusak: 'This invitation link is cut off', rusakIsi: 'Open it again from the original message, or ask the business owner to resend it.',
  },
  es: {
    judul: 'Invitación a una sucursal · Kloply',
    awal: 'Te invitaron a encargarte de una sucursal',
    isi: 'Abre la invitación en la app Kloply. Verás quién te invitó antes de aceptar.',
    buka: 'Abrir en Kloply',
    salin: 'Copiar código',
    disalin: 'Código copiado',
    gagalSalin: 'No se copió. Mantén presionado el código para copiarlo.',
    belum: '¿No tienes Kloply en este teléfono?',
    belumIsi: 'Instala Kloply y abre este enlace de nuevo. O copia el código y elige “¿Te invitaron a una sucursal?” en la primera pantalla de Kloply.',
    kode: 'Código de invitación',
    batas: 'Vale 3 días desde que se creó, para una sola persona. No lo reenvíes.',
    diam: '¿No se abrió? Quizá Kloply no está instalado en este teléfono.',
    lain: 'Kloply solo está disponible para teléfonos Android. Abre este enlace en tu Android.',
    rusak: 'Este enlace de invitación está cortado',
    rusakIsi: 'Ábrelo de nuevo desde el mensaje original o pide al dueño que lo reenvíe.',
  },
  pt: {
    judul: 'Convite de uma loja · Kloply',
    awal: 'Você foi convidado a cuidar de uma loja',
    isi: 'Abra o convite no app Kloply. Você verá quem convidou antes de aceitar.',
    buka: 'Abrir no Kloply',
    salin: 'Copiar código',
    disalin: 'Código copiado',
    gagalSalin: 'Não foi copiado. Segure o código para copiar.',
    belum: 'Não tem o Kloply neste celular?',
    belumIsi: 'Instale o Kloply e abra este link de novo. Ou copie o código e escolha “Recebeu convite de uma loja?” na primeira tela do Kloply.',
    kode: 'Código do convite',
    batas: 'Vale por 3 dias desde a criação, para uma pessoa só. Não encaminhe.',
    diam: 'Não abriu? Talvez o Kloply não esteja instalado neste celular.',
    lain: 'O Kloply só está disponível para celulares Android. Abra este link no seu Android.',
    rusak: 'Este link de convite está cortado',
    rusakIsi: 'Abra de novo pela mensagem original ou peça ao dono para reenviar.',
  },
  ms: {
    judul: 'Jemputan cawangan · Kloply',
    awal: 'Anda dijemput mengurus cawangan',
    isi: 'Buka jemputan ini dalam aplikasi Kloply. Anda boleh lihat siapa yang menjemput sebelum menerimanya.',
    buka: 'Buka di Kloply',
    salin: 'Salin kod',
    disalin: 'Kod disalin',
    gagalSalin: 'Belum disalin. Tekan lama kod itu untuk menyalinnya sendiri.',
    belum: 'Belum ada Kloply di telefon ini?',
    belumIsi: 'Pasang Kloply, kemudian buka link ini semula. Atau salin kodnya, dan pilih “Ada jemputan cawangan?” di skrin pertama Kloply.',
    kode: 'Kod jemputan',
    batas: 'Sah 3 hari sejak dibuat, untuk seorang sahaja. Jangan majukan kepada orang lain.',
    diam: 'Tidak terbuka? Kloply mungkin belum dipasang di telefon ini.',
    lain: 'Kloply hanya ada untuk telefon Android. Buka link ini di telefon Android anda.',
    rusak: 'Link jemputan ini terpotong',
    rusakIsi: 'Buka semula daripada mesej asal, atau minta pemilik menghantarnya semula.',
  },
  vi: {
    judul: 'Lời mời vào chi nhánh · Kloply',
    awal: 'Bạn được mời quản lý một chi nhánh',
    isi: 'Mở lời mời trong ứng dụng Kloply. Bạn sẽ thấy ai mời trước khi đồng ý.',
    buka: 'Mở trong Kloply',
    salin: 'Sao chép mã',
    disalin: 'Đã sao chép mã',
    gagalSalin: 'Chưa sao chép được. Nhấn giữ mã để tự sao chép.',
    belum: 'Điện thoại này chưa có Kloply?',
    belumIsi: 'Cài Kloply rồi mở lại link này. Hoặc sao chép mã và chọn “Có lời mời vào chi nhánh?” ở màn hình đầu tiên của Kloply.',
    kode: 'Mã mời',
    batas: 'Có hiệu lực 3 ngày từ khi tạo, cho một người. Đừng chuyển tiếp.',
    diam: 'Không mở được? Có thể điện thoại này chưa cài Kloply.',
    lain: 'Kloply hiện chỉ có cho điện thoại Android. Hãy mở link này trên điện thoại Android của bạn.',
    rusak: 'Link mời này bị cắt mất một phần',
    rusakIsi: 'Hãy mở lại từ tin nhắn gốc, hoặc nhờ chủ quán gửi lại.',
  },
  th: {
    judul: 'คำเชิญเข้าสาขา · Kloply',
    awal: 'คุณได้รับเชิญให้ดูแลสาขา',
    isi: 'เปิดคำเชิญในแอป Kloply คุณจะเห็นว่าใครเชิญก่อนกดรับ',
    buka: 'เปิดใน Kloply',
    salin: 'คัดลอกรหัส',
    disalin: 'คัดลอกรหัสแล้ว',
    gagalSalin: 'ยังไม่ได้คัดลอก กดค้างที่รหัสเพื่อคัดลอกเอง',
    belum: 'มือถือเครื่องนี้ยังไม่มี Kloply ใช่ไหม',
    belumIsi: 'ติดตั้ง Kloply แล้วเปิดลิงก์นี้อีกครั้ง หรือคัดลอกรหัส แล้วเลือก “มีคำเชิญเข้าสาขาไหม” ในหน้าแรกของ Kloply',
    kode: 'รหัสคำเชิญ',
    batas: 'ใช้ได้ 3 วันนับจากวันที่สร้าง สำหรับหนึ่งคน อย่าส่งต่อ',
    diam: 'เปิดไม่ได้ใช่ไหม มือถือเครื่องนี้อาจยังไม่ได้ติดตั้ง Kloply',
    lain: 'Kloply มีเฉพาะมือถือ Android เปิดลิงก์นี้ในมือถือ Android ของคุณ',
    rusak: 'ลิงก์คำเชิญนี้ไม่ครบ',
    rusakIsi: 'เปิดอีกครั้งจากข้อความเดิม หรือขอให้เจ้าของส่งใหม่',
  },
  tr: {
    judul: 'Şube daveti · Kloply',
    awal: 'Bir şubeyi yönetmeye davet edildiniz',
    isi: 'Daveti Kloply uygulamasında açın. Kabul etmeden önce kimin davet ettiğini görürsünüz.',
    buka: 'Kloply’de aç',
    salin: 'Kodu kopyala',
    disalin: 'Kod kopyalandı',
    gagalSalin: 'Kopyalanmadı. Kopyalamak için koda basılı tutun.',
    belum: 'Bu telefonda Kloply yok mu?',
    belumIsi: 'Kloply’yi yükleyip bu bağlantıyı yeniden açın. Ya da kodu kopyalayıp Kloply’nin ilk ekranında “Şube davetiniz mi var?” seçeneğine dokunun.',
    kode: 'Davet kodu',
    batas: 'Oluşturulduktan sonra 3 gün, tek kişi için geçerlidir. Başkasına iletmeyin.',
    diam: 'Açılmadı mı? Kloply bu telefonda yüklü olmayabilir.',
    lain: 'Kloply yalnızca Android telefonlarda kullanılabilir. Bu bağlantıyı Android telefonunuzda açın.',
    rusak: 'Bu davet bağlantısı yarım kalmış',
    rusakIsi: 'Özgün mesajdan yeniden açın ya da işletme sahibinden tekrar göndermesini isteyin.',
  },
  ar: {
    judul: 'دعوة إلى فرع · Kloply',
    awal: 'أنت مدعو لإدارة فرع',
    isi: 'افتح الدعوة في تطبيق Kloply. سترى من دعاك قبل القبول.',
    buka: 'افتح في Kloply',
    salin: 'نسخ الرمز',
    disalin: 'تم نسخ الرمز',
    gagalSalin: 'لم يُنسخ. اضغط مطولًا على الرمز لنسخه بنفسك.',
    belum: 'ليس لديك Kloply على هذا الهاتف؟',
    belumIsi: 'ثبّت Kloply ثم افتح هذا الرابط مرة أخرى. أو انسخ الرمز واختر “لديك دعوة إلى فرع؟” في الشاشة الأولى من Kloply.',
    kode: 'رمز الدعوة',
    batas: 'صالح لمدة 3 أيام من إنشائه، ولشخص واحد. لا تُعد توجيهه.',
    diam: 'لم يفتح؟ ربما لم يُثبَّت Kloply على هذا الهاتف.',
    lain: 'يتوفر Kloply لهواتف Android فقط. افتح هذا الرابط على هاتف Android.',
    rusak: 'رابط الدعوة هذا مقطوع',
    rusakIsi: 'افتحه مرة أخرى من الرسالة الأصلية، أو اطلب من مالك النشاط إعادة إرساله.',
  },
};
const bahasa = bahasaDari(navigator.languages?.length ? navigator.languages : [navigator.language ?? '']);
const t = TEKS[bahasa];
const layar = document.getElementById('layar');
const pesan = document.getElementById('pesan');

/** Semua teks dipasang sebagai teks, bukan HTML. */
function h(tag, sifat, ...anak) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(sifat ?? {})) k.startsWith('on') ? e.addEventListener(k.slice(2), v) : e.setAttribute(k, v);
  e.append(...anak);
  return e;
}

let jamPesan;
function kabari(teks) {
  clearTimeout(jamPesan);
  pesan.replaceChildren(h('div', null, h('span', null, teks)));
  jamPesan = setTimeout(() => pesan.replaceChildren(), 6000);
}

async function salin(kode) {
  try {
    await navigator.clipboard.writeText(kode);
    kabari(t.disalin);
  } catch {
    getSelection().selectAllChildren(document.getElementById('kode'));
    kabari(t.gagalSalin);
  }
}

/** Kalau aplikasinya terbuka, halaman ini tersembunyi sebelum waktunya habis. */
function tungguTerbuka() {
  const batal = new AbortController();
  const jam = setTimeout(() => { batal.abort(); kabari(t.diam); }, 2500); // [D]
  document.addEventListener('visibilitychange', () => { clearTimeout(jam); batal.abort(); }, { signal: batal.signal });
}

function tampilkan() {
  const kode = /^#([0-9a-f]{32})$/i.exec(location.hash)?.[1].toLowerCase();
  const android = /Android/i.test(navigator.userAgent);
  document.documentElement.lang = bahasa;
  document.documentElement.dir = bahasa === 'ar' ? 'rtl' : 'ltr';
  document.title = t.judul;
  const judul = h('h1', { tabindex: '-1' }, kode ? t.awal : t.rusak);
  if (!kode) return layar.replaceChildren(h('div', { class: 'kosong' }, judul, h('p', { class: 'kecil' }, t.rusakIsi)));
  layar.replaceChildren(
    h('div', { class: 'undangan' },
      judul, h('p', null, android ? t.isi : t.lain),
      h('div', { class: 'info tumpuk' }, h('p', { class: 'ket' }, t.kode), h('p', { id: 'kode', class: 'kode' }, kode)),
      h('p', { class: 'kecil' }, t.batas),
      ...(android ? [h('h2', null, t.belum), h('p', { class: 'kecil' }, t.belumIsi)] : [])),
    h('div', { class: 'kaki' },
      ...(android ? [h('a', { class: 'tombol utama', href: `kloply://join/${kode}`, onclick: tungguTerbuka }, t.buka)] : []),
      h('button', { type: 'button', class: 'tombol', onclick: () => salin(kode) }, t.salin)),
  );
}

// Link kedua yang dibuka di halaman yang sama hanya mengganti bagian setelah #.
addEventListener('hashchange', tampilkan);
tampilkan();
