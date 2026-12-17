#!/usr/bin/env python3
"""Positive and deliberately broken fixtures for weapon visual QA (no Minecraft process)."""
import csv
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from PIL import Image, ImageDraw

import weapon_visual as qa


def box(a,b,face="south",rotation=None):
    e={"from":a,"to":b,"faces":{face:{"texture":"#m"}}}
    if rotation:
        e["rotation"]=rotation
    return e


class GeometryTests(unittest.TestCase):
    def test_overlap_and_internal_joint(self):
        a=box([0,0,0],[4,4,4])
        b=box([2,2,1],[6,6,4])
        self.assertEqual(qa.element_metrics([a,b])["coplanar_candidates"],1)
        c=box([0,0,4],[4,4,8],"north")
        self.assertEqual(qa.element_metrics([a,c])["coplanar_candidates"],0)

    def test_rotated_overlap(self):
        rotation={"axis":"z","angle":22.5,"origin":[8,8,8],"rescale":False}
        a=box([5,5,7],[9,9,9],rotation=rotation)
        b=box([7,7,7],[11,11,9],rotation=rotation)
        self.assertEqual(qa.element_metrics([a,b])["rotated_conflicts"],1)
        b["to"][2]=9.03
        self.assertEqual(qa.element_metrics([a,b])["coplanar_candidates"],0)

    def test_invalid_bounds(self):
        self.assertEqual(qa.element_metrics([box([0,0,0],[33,1,1])])["invalid_elements"],1)

    def test_obj_direction(self):
        with tempfile.TemporaryDirectory() as d:
            p=Path(d)/"mesh.obj"
            p.write_text("v 0 0 0\nv 1 0 0\nv 0 1 0\nf 1 2 3\nf 3 2 1\nf 1 2 3\n",encoding="utf-8")
            with patch.object(qa,"resource",return_value=p):
                metrics,_=qa.obj_metrics("slavicmyths:mesh.obj")
            self.assertEqual(metrics["duplicate_faces"],1)
            self.assertEqual(metrics["opposing_exact_faces"],2)


class CaptureTests(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.directory=Path(self.temp.name)
        self.names=sorted(qa.required_regression_frames())
        self.rows=[]
        for i,name in enumerate(self.names):
            hand="OFF_HAND" if "-off_hand-" in name or "-off_hand." in name else "MAIN_HAND"
            view="THIRD_PERSON_BACK" if "third_person_back" in name else "THIRD_PERSON_FRONT" if "third_person_front" in name else "FIRST_PERSON"
            swing=0
            tick=i+1
            if name.startswith("swing-"):
                frame=int(name[-6:-4])
                swing=(frame%6)/6
                tick=100+frame
            self.rows.append(dict(frame=name,item="qa_fixture",view=view,hand=hand,use_ticks=0,charged="false",swing=swing,client_tick=tick,pull=0,pulling=0))
            im=Image.new("RGB",(320,180),(40,60,90))
            ImageDraw.Draw(im).rectangle((170,100,210,165),fill=(160,i%256,80))
            im.save(self.directory/name)
        self.write_rows()
        (self.directory/"expected-frames.txt").write_text("\n".join(self.names)+"\n",encoding="utf-8")

    def write_rows(self):
        with (self.directory/"states.tsv").open("w",encoding="utf-8",newline="") as out:
            writer=csv.DictWriter(out,fieldnames=list(self.rows[0]),delimiter="\t")
            writer.writeheader()
            writer.writerows(self.rows)

    def check(self, model=None):
        with patch.object(qa,"json_model",return_value=model):
            return qa.check_regression_item(self.directory,"qa_fixture")

    def test_complete(self):
        result=self.check()
        self.assertEqual(result["frames"],71)
        self.assertEqual(result["art_status"],"REVIEW_REQUIRED")

    def test_missing_frame(self):
        (self.directory/self.names[0]).unlink()
        with self.assertRaises(ValueError):
            self.check()

    def test_wrong_item(self):
        self.rows[0]["item"]="wrong_item"
        self.write_rows()
        with self.assertRaises(ValueError):
            self.check()

    def test_no_swing(self):
        for row in self.rows:
            row["swing"]=0
        self.write_rows()
        with self.assertRaises(ValueError):
            self.check()

    def test_ranged_missing_states(self):
        with self.assertRaises(ValueError):
            self.check({"overrides":[{"predicate":{"pulling":1},"model":"slavicmyths:item/test"}]})

    def ranged_fixture(self):
        for hand in ("main_hand","off_hand"):
            for view in ("first_person","third_person_front"):
                tag=hand+"-"+view
                for i,power in enumerate((.2,.75,1.0)):
                    name="draw-%d-%s.png"%(i,tag)
                    self.names.append(name)
                    self.rows.append(dict(frame=name,item="qa_fixture",view=view.upper(),hand=hand.upper(),
                        use_ticks=(5,18,30)[i],charged="false",swing=0,client_tick=200+i,pull=power,pulling=1))
                for ammo in ("arrow","firework"):
                    name="loaded-"+ammo+"-"+tag+".png"
                    self.names.append(name)
                    self.rows.append(dict(frame=name,item="qa_fixture",view=view.upper(),hand=hand.upper(),
                        use_ticks=0,charged="true",swing=0,client_tick=300,pull=0,pulling=0))
        for name in self.names:
            if not (self.directory/name).exists():
                Image.open(self.directory/self.names[0]).save(self.directory/name)
        self.write_rows()
        (self.directory/"expected-frames.txt").write_text("\n".join(self.names)+"\n",encoding="utf-8")
        return {"overrides":[{"predicate":{"pulling":1,"pull":p},"model":"test"} for p in (0,.58,.9)]+[{"predicate":{"charged":1},"model":"test"}]}

    def test_ranged_complete(self):
        model=self.ranged_fixture()
        result=self.check(model)
        self.assertEqual((result["frames"],result["draw_states"],result["charged_states"]),(91,12,8))

    def test_ranged_wrong_predicate(self):
        model=self.ranged_fixture()
        row=next(row for row in self.rows if row["frame"].startswith("draw-1-"))
        row["pull"]=.2
        self.write_rows()
        with self.assertRaises(ValueError):
            self.check(model)

    def test_ranged_wrong_charge(self):
        model=self.ranged_fixture()
        row=next(row for row in self.rows if row["frame"].startswith("loaded-arrow-"))
        row["charged"]="false"
        self.write_rows()
        with self.assertRaises(ValueError):
            self.check(model)

    def test_blank_frame(self):
        Image.new("RGB",(320,180)).save(self.directory/self.names[0])
        with self.assertRaises(ValueError):
            self.check()


if __name__=="__main__":
    unittest.main()
