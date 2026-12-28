from pathlib import Path
import re
ROOT=Path(__file__).resolve().parents[2]
def load(path):
    source=Path(path).read_text()
    return re.sub(r'#moj_import <([^>]+)>',lambda m:load(ROOT/'src/main/resources/assets/minecraft/shaders/include'/m.group(1)),source)
