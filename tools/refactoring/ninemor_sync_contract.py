"""Verify the original native owner/serializer order, including repeated head slots."""
import re
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
BASE=ROOT/"src/main/java/org/slavicmyths/entity/boss/mor/ninemor"
def verify():
    s=(BASE/"NineMorSerpent.java").read_text(encoding="utf-8")
    slots=re.findall(r"SynchedEntityData\.defineId\(NineMorSerpent\.class,\s*EntityDataSerializers\.(\w+)\)",s)
    assert slots==["INT","INT","FLOAT","FLOAT","INT","INT","INT","INT","FLOAT","FLOAT","BOOLEAN"],slots
    flat=re.sub(r"\s+","",s)
    for snippet in [
      "HEADS=newEntityDataAccessor[9]",
      "for(inti=0;i<HEADS.length;i++)HEADS[i]=SynchedEntityData.defineId",
      "HEAD_TARGETS=newEntityDataAccessor[9]",
      "HEAD_YAWS=newEntityDataAccessor[9],HEAD_PITCHES=newEntityDataAccessor[9]",
      "for(inti=0;i<9;i++){HEAD_TARGETS[i]=SynchedEntityData.defineId",
      "for(EntityDataAccessor<Integer>head:HEADS)builder.define(head,0)",
      "for(inti=0;i<9;i++){builder.define(HEAD_TARGETS[i],-1);builder.define(HEAD_YAWS[i],0F);builder.define(HEAD_PITCHES[i],0F);}",
      "builder.define(FLIGHT,0);builder.define(FLIGHT_AGE,0);builder.define(RITUAL_AGE,0);builder.define(TAIL_MASK,0);builder.define(AIM_YAW,0F);builder.define(AIM_PITCH,0F);builder.define(HAS_GAZE,false);"
    ]: assert snippet in flat,snippet
    for p in BASE.rglob("*.java"):
        if p.name!="NineMorSerpent.java": assert "SynchedEntityData.defineId" not in p.read_text(encoding="utf-8"),p
    print("PASS Nine Mor native 43 slots (9 + 27 + 7), original serializer and define defaults")
if __name__=="__main__":verify()
