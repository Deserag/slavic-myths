"""Author the missing 32px weapon skill sprites; preserve all existing approved artwork."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/slavicmyths/textures/gui/weapon_skills"
NAMES = ("critical_strike", "split_blade_mode", "serpent_blade_wave", "skarapeya_needle_shot", "shadow_knife_throw", "volcanic_flail_cast", "karachun_scythe_swing", "sling_basic_shot")


def sprite(name):
    im = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(im)
    def line(points, color, width=1): d.line(points, fill=color, width=width)
    def blade(a, b, dark, light):
        x,y=a; ex,ey=b
        line([(x+1,y+1),(ex+1,ey+1)],dark,4)
        line([a,b],light,2)
        line([(x-3,y-2),(x+3,y+3)],"#d9b866",2)
        line([(x-4,y+4),a],"#624738",3)
    if name == "critical_strike":
        d.polygon([(16,2),(19,11),(28,7),(23,16),(30,20),(20,21),(16,30),(12,22),(3,25),(8,16),(2,12),(12,11)],fill="#63412f")
        d.polygon([(16,5),(18,13),(25,10),(21,16),(26,19),(19,19),(16,26),(14,20),(7,22),(11,16),(6,13),(14,13)],fill="#f0b850")
        blade((11,23),(24,7),"#8b622c","#fff4c4")
    elif name == "split_blade_mode":
        blade((8,24),(12,7),"#473868","#d7c8ff")
        blade((23,24),(19,7),"#245851","#b9f4ce")
        line([(4,13),(3,8),(7,4),(12,3)],"#a891e7",2)
        d.polygon([(12,3),(8,1),(9,6)],fill="#f1e8ff")
        line([(27,18),(28,24),(24,28),(19,29)],"#66d89a",2)
        d.polygon([(19,29),(23,31),(22,26)],fill="#c5ffcf")
    elif name == "serpent_blade_wave":
        d.arc((2,2,29,29),202,322,fill="#274d49",width=7)
        d.arc((3,1,29,27),205,323,fill="#70d49e",width=4)
        d.arc((5,1,29,25),218,313,fill="#e3ffc6",width=2)
        blade((8,26),(23,8),"#3b3d59","#e4defa")
        for x,y in [(5,7),(8,4),(15,2),(26,20),(29,15)]: d.point((x,y),fill="#9bef9e")
    elif name == "skarapeya_needle_shot":
        for offset in range(3): line([(2,25-offset*4),(15,12-offset*2)], ["#284c4e","#4c9672","#8cdd93"][offset],1)
        d.polygon([(10,23),(21,6),(28,2),(25,10),(15,24)],fill="#204c4b")
        d.polygon([(12,21),(23,6),(27,3),(23,10)],fill="#b1f5a2")
        line([(12,22),(23,7)],"#efffe0")
        d.ellipse((6,22,10,26),fill="#75d765")
        for x,y in [(18,25),(27,14),(7,11)]: d.point((x,y),fill="#83c769")
    elif name == "shadow_knife_throw":
        for a,b in [((2,21),(12,11)),((4,28),(14,18)),((1,26),(8,19))]:line([a,b],"#59417f",2)
        blade((12,20),(27,3),"#67428e","#efe4ff")
        line([(8,25),(17,16)],"#a57ad8",2)
        d.arc((6,7,27,29),60,170,fill="#9d70d2",width=2)
    elif name == "volcanic_flail_cast":
        line([(3,27),(10,20)],"#784a38",4)
        line([(3,26),(10,19)],"#ffb34e",1)
        line([(10,20),(12,16),(17,17),(17,12),(21,10)],"#7c7778",3)
        line([(10,19),(12,15),(17,16),(17,11),(21,9)],"#e3cfb2",1)
        d.polygon([(20,12),(17,8),(20,7),(19,3),(23,5),(26,2),(27,6),(31,8),(28,11),(28,15),(24,13)],fill="#942f28")
        d.ellipse((20,5,28,13),fill="#f17926")
        d.polygon([(23,12),(22,8),(25,5),(25,9),(28,10)],fill="#fff0b1")
        d.arc((5,1,30,27),190,285,fill="#b34825",width=2)
        d.arc((4,1,29,25),200,270,fill="#ffb34e",width=1)
    elif name == "karachun_scythe_swing":
        line([(5,28),(22,7)],"#51406d",4)
        line([(5,27),(22,6)],"#b1a3d8",2)
        d.arc((10,2,30,18),185,310,fill="#775b9c",width=5)
        d.arc((11,1,30,16),195,315,fill="#ebe1ff",width=2)
        d.arc((1,5,28,29),65,165,fill="#704e9f",width=2)
        for x,y in [(3,9),(9,3),(25,23)]:d.point((x,y),fill="#c3a9ed")
    elif name == "sling_basic_shot":
        for dy in [0,5,10]:line([(2,18+dy),(16,7+dy)],"#79735b",1)
        d.polygon([(17,6),(23,3),(29,8),(28,15),(21,19),(15,14)],fill="#514b40")
        d.polygon([(18,6),(23,4),(27,8),(22,12),(16,12)],fill="#d6c9a0")
        d.polygon([(22,12),(27,8),(27,14),(21,17)],fill="#a89a72")
        d.point((21,6),fill="#fff0c1")
    else: raise ValueError(name)
    return im


if __name__ == "__main__":
    for name in NAMES:
        sprite(name).save(OUT / (name + ".png"))
    print("Authored eight distinct transparent skill sprites; existing artwork preserved")
