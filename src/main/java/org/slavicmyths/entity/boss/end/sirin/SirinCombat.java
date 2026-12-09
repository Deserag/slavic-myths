package org.slavicmyths.entity.boss.end.sirin;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Server-authoritative prototype attacks: locked telegraphs, limited player damage and no block destruction. */
final class SirinCombat {
    private final Sirin boss;
    private SirinSkill skill=SirinSkill.NONE,last=SirinSkill.NONE;
    private int age,cooldown=10;
    private Vec3 focus=Vec3.ZERO,source=Vec3.ZERO,dir=new Vec3(0,0,1);
    SirinCombat(Sirin boss){this.boss=boss;}
    boolean casting(){return skill!=SirinSkill.NONE;}
    boolean recovery(){return cooldown>0;}
    boolean closeRange(){return casting()&&(skill.kind==SirinSkill.Kind.TRIDENT||skill.kind==SirinSkill.Kind.SPEAR||skill.kind==SirinSkill.Kind.WING)&&!skill.dive();}
    boolean diving(){return casting()&&skill.dive()&&age>=skill.impact-10&&age<=skill.impact+3;}
    void cancel(){skill=SirinSkill.NONE;age=0;cooldown=10;boss.publish(skill,0);}
    void tick(ServerLevel w,Player target){
        if(!casting()){
            if(cooldown>0){cooldown--;return;}
            var pool=SirinSkill.pool(boss.phase()).stream().filter(s->s!=last).toList();
            skill=pool.get(boss.getRandom().nextInt(pool.size()));last=skill;age=0;
            focus=target.position();source=boss.position().add(0,2.4,0);
            Vec3 delta=focus.add(0,1,0).subtract(source);dir=delta.lengthSqr()<.01?new Vec3(0,0,1):delta.normalize();
            boss.playSound(SirinContent.sound(SirinContent.Cue.valueOf(skill.kind.name())),1.4F,1F);
        }
        age++;boss.publish(skill,age);
        if(age<skill.impact&&age%4==0)telegraph(w);
        if(skill.hits(age))impact(w);
        if(age>=skill.duration){skill=SirinSkill.NONE;age=0;cooldown=boss.phase()==3?22:34;boss.publish(skill,0);}
    }
    private Vec3 home(){return Vec3.atBottomCenterOf(boss.arena());}
    private boolean inside(Vec3 at){return at.subtract(home()).horizontalDistanceSqr()<=29*29&&at.y>=home().y-1&&at.y<=home().y+26;}
    private SimpleParticleType particles(){return skill.kind==SirinSkill.Kind.VOID||skill==SirinSkill.VOID_SPEAR||skill==SirinSkill.VOID_STORM||skill==SirinSkill.COLLISION?ParticleTypes.PORTAL:ParticleTypes.CLOUD;}
    private void point(ServerLevel w,Vec3 at,SimpleParticleType type){if(inside(at))w.sendParticles(type,at.x,at.y,at.z,1,.06,.06,.06,0);}
    private void ring(ServerLevel w,Vec3 center,double radius,SimpleParticleType type){
        for(int i=0;i<32;i++){double a=i*Math.PI/16;point(w,center.add(Math.cos(a)*radius,.25,Math.sin(a)*radius),type);}
    }
    private void line(ServerLevel w,Vec3 start,Vec3 vector,double length,SimpleParticleType type){
        for(int i=0;i<=24;i++)point(w,start.add(vector.scale(length*i/24)),type);
    }
    private boolean near(Player p,Vec3 at,double radius,double height){
        Vec3 d=p.position().subtract(at);return d.horizontalDistanceSqr()<=radius*radius&&Math.abs(d.y)<=height;
    }
    private boolean ray(Player p,Vec3 start,Vec3 vector,double length,double width){
        Vec3 d=p.position().add(0,p.getBbHeight()*.5,0).subtract(start);double along=d.dot(vector);
        return along>=0&&along<=length&&d.subtract(vector.scale(along)).lengthSqr()<=width*width;
    }
    private Vec3 fan(int i){double a=i*.19,c=Math.cos(a),s=Math.sin(a);return new Vec3(dir.x*c-dir.z*s,dir.y,dir.x*s+dir.z*c);}
    private boolean fanHit(Player p,int n,double len,double width){for(int i=-n;i<=n;i++)if(ray(p,source,fan(i),len,width))return true;return false;}
    private void push(Player p,Vec3 at,double power,double lift){
        Vec3 d=p.position().subtract(at);Vec3 h=new Vec3(d.x,0,d.z);if(h.lengthSqr()<.01)return;
        Vec3 velocity=h.normalize().scale(power);
        // Keep knockback inside the encounter floor; never intentionally fling players into the void.
        if(!inside(p.position().add(velocity.scale(8))))velocity=Vec3.ZERO;
        p.push(velocity.x,lift,velocity.z);p.hurtMarked=true;
    }
    private void hit(Player p,Vec3 at,int damage,double power,double lift){
        if(p.hurt(boss.damageSources().mobAttack(boss),damage)&&(power!=0||lift!=0))push(p,at,power,lift);
    }
    private Vec3 center(){return switch(skill){
        case WIND_WAVE,WING_SLAP,DOUBLE_FLAP,WING_SPIN,SIX_WING_STORM,TRIDENT_SPIN,CROSS_SLASH,SONG->boss.position();
        default->focus;
    };}
    private void telegraph(ServerLevel w){
        switch(skill){
            case WIND_BLADES,FEATHER_VOLLEY,VOID_STORM-> {for(int i=-2;i<=2;i++)line(w,source,fan(i),24,particles());}
            case VOID_BEAM,TRIDENT_THROW,WIND_SPEAR,VOID_SPEAR->line(w,source,dir,27,particles());
            case TRIDENT_THRUST,DOUBLE_THRUST->line(w,source,dir,12,particles());
            case SONG,ECLIPSE,SIX_WING_STORM-> {for(int r=4;r<=24;r+=5)ring(w,home(),r,particles());}
            case WIND_WAVE->ring(w,center(),14,particles());
            case WING_SLAP,DOUBLE_FLAP,WING_SPIN,TRIDENT_SPIN,CROSS_SLASH->ring(w,center(),8,particles());
            case TORNADO,VOID_RIFT-> {for(int i=-1;i<=1;i++)ring(w,focus.add(i*5,0,0),3,particles());}
            case WIND_PULL,VOID_SPHERE,COLLISION->ring(w,focus,7,particles());
            default->ring(w,focus,5,particles());
        }
    }
    private void impact(ServerLevel w){
        Vec3 c=center();int stage=(age-skill.impact)/12;var type=particles();
        if(skill==SirinSkill.TRIDENT_THROW||skill==SirinSkill.WIND_SPEAR||skill==SirinSkill.VOID_SPEAR){
            boss.throwWeapon(w,focus,skill==SirinSkill.VOID_SPEAR,skill.damage);
            line(w,source,dir,27,type);return;
        }
        switch(skill){
            case WIND_BLADES,FEATHER_VOLLEY,VOID_STORM->{for(int i=-2;i<=2;i++)line(w,source,fan(i),24,type);}
            case VOID_BEAM,TRIDENT_THROW,WIND_SPEAR,VOID_SPEAR,TRIDENT_THRUST,DOUBLE_THRUST->line(w,source,dir,skill==SirinSkill.TRIDENT_THRUST||skill==SirinSkill.DOUBLE_THRUST?12:27,type);
            case SONG,SIX_WING_STORM->ring(w,home(),5+stage*5,type);
            case ECLIPSE->{for(int i=4;i<=24;i+=5)ring(w,home(),i,type);}
            case TORNADO,VOID_RIFT->{for(int i=-1;i<=1;i++){Vec3 at=focus.add(i*5,0,0);for(int y=0;y<8;y+=2)ring(w,at.add(0,y,0),2.5,type);}}
            default->ring(w,c,skill==SirinSkill.WIND_WAVE?14:7,type);
        }
        for(var p:w.players()){
            if(!boss.eligible(p))continue;
            boolean struck=switch(skill){
                case WIND_WAVE->near(p,c,14,7)&&p.position().subtract(c).horizontalDistanceSqr()>3*3;
                case WIND_BLADES,FEATHER_VOLLEY,VOID_STORM->fanHit(p,2,24,1.8);
                case VOID_BEAM->ray(p,source,dir,29,2.4);
                case TRIDENT_THROW,WIND_SPEAR,VOID_SPEAR->ray(p,source,dir,27,1.65)||(skill==SirinSkill.VOID_SPEAR&&near(p,focus,4,4));
                case TRIDENT_THRUST,DOUBLE_THRUST->ray(p,source,dir,12,2.5)||near(p,boss.position(),5,5);
                case WING_SLAP->near(p,c,7,6)&&p.position().subtract(c).dot(dir)>-1;
                case DOUBLE_FLAP->near(p,c,8,7)&&(stage==0?p.getX()>=c.x:p.getX()<c.x);
                case WING_SPIN,TRIDENT_SPIN,CROSS_SLASH->near(p,c,9,7);
                case TORNADO,VOID_RIFT->near(p,focus.add(-5,0,0),3,10)||near(p,focus,3,10)||near(p,focus.add(5,0,0),3,10);
                case WIND_PULL,VOID_SPHERE,COLLISION->near(p,focus,7,8);
                case DIVE,TRIDENT_DIVE,SPEAR_DIVE->near(p,focus,5,5)||near(p,boss.position(),5,5);
                case SPEAR_DANCE->near(p,focus.add(Math.cos(stage*2.1)*3,0,Math.sin(stage*2.1)*3),4.5,5);
                case SONG,SIX_WING_STORM->Math.abs(Math.sqrt(p.position().subtract(home()).horizontalDistanceSqr())-(5+stage*5))<=2.4&&p.getY()<=home().y+(skill==SirinSkill.SONG?1.6:5);
                case ECLIPSE->p.position().subtract(home()).horizontalDistanceSqr()>6*6&&Math.floorMod((int)Math.floor((Math.atan2(p.getZ()-home().z,p.getX()-home().x)+Math.PI)*4/Math.PI),2)==0;
                default->false;
            };
            if(!struck)continue;
            double power=switch(skill){case WIND_PULL,VOID_SPHERE->-.55;case VOID_BEAM,VOID_RIFT,ECLIPSE,SONG,TRIDENT_THROW,TRIDENT_THRUST,DOUBLE_THRUST,VOID_SPEAR->0;default->.48;};
            double lift=switch(skill){case TORNADO->.65;case DIVE,TRIDENT_DIVE,SPEAR_DIVE->.32;default->.12;};
            hit(p,c,skill.damage,power,lift);
        }
    }
}
