"""Check the exported framebuffer for the test pack's red underside against its blue sides and particle sprite."""
from pathlib import Path
from PIL import Image, ImageStat

root = Path(__file__).resolve().parents[3]
image = Image.open(root/'deliverables/r2b1/mud-face-test.png').convert('RGB')
w, h = image.size
sample = image.crop((w//4, h//4, w//3, h//3))
red, green, blue = ImageStat.Stat(sample).mean
print(f'Actual first-person frame, mean RGB {red:.2f}, {green:.2f}, {blue:.2f}; extrema {sample.getextrema()}')
assert red > 2*blue and red > 2*green and max(v for _,v in sample.getextrema()) <= 26
