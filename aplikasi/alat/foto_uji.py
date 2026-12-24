"""Tangkapan layar tiruan ringkasan kasir untuk menguji pembaca foto di emulator. Semua nama dan angka rekaan.

Pakai: python3 foto_uji.py <hasil.png>
"""
import subprocess, sys, tempfile
from pathlib import Path

ISI = [("Kopi Susu Gula Aren", 41, 18000), ("Cafe Latte", 18, 25000), ("Americano", 12, 20000), ("Es Teh Manis", 37, 6000), ("Matcha Latte", 9, 27000),
       ("Roti Bakar Cokelat Keju", 14, 17000), ("Croissant Butter", 7, 22000), ("Es Krim Vanila", 5, 12000), ("Air Mineral 600 ml", 23, 5000), ("Ayam Geprek Lv 3", 16, 21000)]

if __name__ == "__main__":
    baris = "".join(f"<div><p><b>{n}</b><br><small>Rp {q * h:,}</small></p><span>{q}</span></div>".replace(",", ".") for n, q, h in ISI)
    gaya = "body{font:16px Roboto,'DejaVu Sans',sans-serif;margin:16px;color:#222}div{display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid #ddd}p{margin:8px 0}small{color:#777}"
    with tempfile.TemporaryDirectory() as d:
        h = Path(d) / "a.html"
        h.write_text(f"<meta charset=utf-8><style>{gaya}</style><h2>Penjualan Produk</h2>{baris}<p>Total {sum(q for _, q, _ in ISI)}</p>", encoding="utf-8")
        subprocess.run(["google-chrome", "--headless", "--no-sandbox", "--hide-scrollbars", "--force-device-scale-factor=3", "--window-size=360,800",
                        f"--screenshot={Path(sys.argv[1]).absolute()}", h.as_uri()], check=True, capture_output=True)
