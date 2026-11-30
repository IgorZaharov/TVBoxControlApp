"""Render the App Store and Google Play images from store_art.html.

Usage (from the repository root):

    python tools/store_art/build_store_art.py            # all images, all languages
    python tools/store_art/build_store_art.py shot1 en   # one image

The script opens store_art.html in headless Microsoft Edge (or Chrome), saves a
screenshot, and makes sure that the PNG has the exact store size and no alpha channel.
"""
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
OUT = ROOT / "store"

# name: (css width, css height, scale, output path pattern)
ARTS = {
    "shot1": (440, 956, 3, "app-store/screenshots/{lang}/01-remote.png"),
    "shot2": (440, 956, 3, "app-store/screenshots/{lang}/02-pairing.png"),
    "shot3": (440, 956, 3, "app-store/screenshots/{lang}/03-keyboard.png"),
    "shot4": (440, 956, 3, "app-store/screenshots/{lang}/04-gyro-mouse.png"),
    "shot5": (440, 956, 3, "app-store/screenshots/{lang}/05-controller.png"),
    "shot6": (440, 956, 3, "app-store/screenshots/{lang}/06-widgets.png"),
    "shot7": (440, 956, 3, "app-store/screenshots/{lang}/07-themes.png"),
    "header": (1920, 823, 2, "app-store/creative/{lang}/product-page-header-3840x1646.png"),
    "search": (1920, 1280, 2, "app-store/creative/{lang}/search-results-3840x2560.png"),
    "searchpreview": (760, 700, 2, "app-store/preview/{lang}/search-result-preview.png"),
    # Google Play: 9:16 phone screenshots and the feature graphic
    "gp1": (432, 768, 2.5, "google-play/screenshots/{lang}/01-remote.png"),
    "gp2": (432, 768, 2.5, "google-play/screenshots/{lang}/02-wifi-bluetooth.png"),
    "gp3": (432, 768, 2.5, "google-play/screenshots/{lang}/03-keyboard.png"),
    "gp4": (432, 768, 2.5, "google-play/screenshots/{lang}/04-gyro-mouse.png"),
    "gp5": (432, 768, 2.5, "google-play/screenshots/{lang}/05-controller.png"),
    "gp6": (432, 768, 2.5, "google-play/screenshots/{lang}/06-ir-buttons.png"),
    "gp7": (432, 768, 2.5, "google-play/screenshots/{lang}/07-widgets.png"),
    "gp8": (432, 768, 2.5, "google-play/screenshots/{lang}/08-themes.png"),
    "gp-feature": (1024, 500, 2, "google-play/feature-graphic/{lang}/feature-graphic-1024x500.png"),
}
# Exact store sizes. The header is 823 CSS px tall, so 2x gives 1646.
SIZES = {
    "shot": (1320, 2868),
    "header": (3840, 1646),
    "search": (3840, 2560),
    "gp": (1080, 1920),
    "gp-feature": (1024, 500),
}
LANGS = ["en", "uk"]


def find_browser():
    candidates = [
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Google\Chrome\Application\chrome.exe",
        shutil.which("msedge") or "",
        shutil.which("google-chrome") or "",
        shutil.which("chromium") or "",
    ]
    for c in candidates:
        if c and os.path.exists(c):
            return c
    sys.exit("Install Microsoft Edge or Google Chrome to render the store art.")


def render(browser, profile, art, lang):
    w, h, scale, pattern = ARTS[art]
    out = OUT / pattern.format(lang=lang)
    out.parent.mkdir(parents=True, exist_ok=True)
    url = (HERE / "store_art.html").as_uri() + f"?art={art}&lang={lang}"
    # The window gets extra height, because headless Edge can take some pixels for its frame.
    # The script crops the image to the exact size after the capture.
    tmp = out.with_suffix(".tmp.png")
    subprocess.run(
        [
            browser, "--headless=new", "--disable-gpu", "--hide-scrollbars",
            "--allow-file-access-from-files", f"--user-data-dir={profile}",
            f"--force-device-scale-factor={scale}", f"--window-size={w},{h + 200}",
            "--virtual-time-budget=6000", f"--screenshot={tmp}", url,
        ],
        check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
    )
    img = Image.open(tmp).convert("RGB").crop((0, 0, round(w * scale), round(h * scale)))
    key = "shot" if art.startswith("shot") else "gp" if art[2:].isdigit() else art
    if key in SIZES and img.size != SIZES[key]:
        img = img.resize(SIZES[key], Image.LANCZOS)
    img.save(out, optimize=True)
    tmp.unlink()
    print(f"{out.relative_to(ROOT)}  {img.size[0]} x {img.size[1]}")


def main():
    arts = [sys.argv[1]] if len(sys.argv) > 1 else list(ARTS)
    langs = [sys.argv[2]] if len(sys.argv) > 2 else LANGS
    browser = find_browser()
    profile = tempfile.mkdtemp(prefix="store-art-")
    try:
        for lang in langs:
            for art in arts:
                render(browser, profile, art, lang)
    finally:
        shutil.rmtree(profile, ignore_errors=True)


if __name__ == "__main__":
    main()
