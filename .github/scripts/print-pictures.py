import base64, glob, io
from PIL import Image

names = glob.glob("*.png") + glob.glob("androidApp/build/outputs/connected_android_test_additional_output/**/*.png", recursive=True)
for name in names:
    picture = Image.open(name).convert("RGB")
    picture.thumbnail((1000, 1000))
    data = io.BytesIO()
    picture.save(data, "JPEG", quality=70)
    text = base64.b64encode(data.getvalue()).decode()
    print("PICTURE", name.replace("\\", "/").split("/")[-1])
    for i in range(0, len(text), 4000):
        print("DATA", text[i:i + 4000])
