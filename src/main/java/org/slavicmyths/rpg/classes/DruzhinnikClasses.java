package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.nbt.CompoundTag;

/** Approved five-stage warrior tree. Class stage is independent of character level. */
public final class DruzhinnikClasses {
    public static final String BASE="druzhinnik", SCHEMA="WarriorSchema", CURRENT="WarriorClass";
    public static final int VERSION=1;
    public record Node(String id,String parent,int stage,int level,int hp,int damage,int armor,int toughness,int attackSpeed,int movement,int knockback,List<String> effects,List<String> skills,String properties) {
        public Node { effects=List.copyOf(effects);skills=List.copyOf(skills); }
    }
    public static final Map<String,Node> ALL;
    private static final String[] SLOT_KEYS={"Active0","Active1","Passive","Passive2"};
    static {
        var m=new LinkedHashMap<String,Node>();
        m.put("druzhinnik",new Node("druzhinnik","",1,1,4,1,0,0,0,0,0,List.of(),List.of("druzhinnik_secha","druzhinnik_stance","druzhinnik_hardening","druzhinnik_awareness"),""));
        m.put("vityaz",new Node("vityaz","druzhinnik",2,10,6,2,0,0,5,0,0,List.of(),List.of("druzhinnik_vityaz_a","druzhinnik_vityaz_b","druzhinnik_vityaz_p","druzhinnik_vityaz_q"),"+5 п.п. критического шанса; Скорость I после убийства на 8 с."));
        m.put("strazh",new Node("strazh","druzhinnik",2,10,8,1,2,0,0,0,0,List.of(),List.of("druzhinnik_strazh_a","druzhinnik_strazh_b","druzhinnik_strazh_p","druzhinnik_strazh_q"),"Износ щита −15%; Сопротивление I на 10 с при HP ниже 30%, КД 60 с."));
        m.put("ratoborets",new Node("ratoborets","vityaz",3,25,8,3,0,0,8,0,0,List.of(),List.of("druzhinnik_ratoborets_a","druzhinnik_ratoborets_b","druzhinnik_ratoborets_p","druzhinnik_ratoborets_q"),"Последовательные заряженные атаки: +3% урона за удар, максимум +15%; сброс через 5 с."));
        m.put("khranitel",new Node("khranitel","strazh",3,25,12,1,3,0,0,0,20,List.of(),List.of("druzhinnik_khranitel_a","druzhinnik_khranitel_b","druzhinnik_khranitel_p","druzhinnik_khranitel_q"),"Пять блоков: 50% предотвращённого урона следующей атакой; Сопротивление I при удержании позиции 3 с."));
        m.put("chernyi_vityaz",new Node("chernyi_vityaz","vityaz",3,25,6,3,0,0,5,0,0,List.of(),List.of("druzhinnik_chernyi_vityaz_a","druzhinnik_chernyi_vityaz_b","druzhinnik_chernyi_vityaz_p","druzhinnik_chernyi_vityaz_q"),"Мор при ударе 25% на 8 с; +15% урона по заражённым; обычное лечение −15%."));
        m.put("oskvernennyi_strazh",new Node("oskvernennyi_strazh","strazh",3,25,10,2,2,0,0,0,15,List.of(),List.of("druzhinnik_oskvernennyi_strazh_a","druzhinnik_oskvernennyi_strazh_b","druzhinnik_oskvernennyi_strazh_p","druzhinnik_oskvernennyi_strazh_q"),"30% Мор при блокировании; урон от заражённых −15%; естественная регенерация −25%."));
        m.put("voevoda",new Node("voevoda","ratoborets",4,40,12,3,2,0,5,0,0,List.of(),List.of("druzhinnik_voevoda_a","druzhinnik_voevoda_b","druzhinnik_voevoda_p","druzhinnik_voevoda_q"),"Союзники в 8 блоках +10% урона; Сила I на 10 с после убийства."));
        m.put("ratnyi_master",new Node("ratnyi_master","ratoborets",4,40,8,4,0,0,10,0,0,List.of("speed1"),List.of("druzhinnik_ratnyi_master_a","druzhinnik_ratnyi_master_b","druzhinnik_ratnyi_master_p","druzhinnik_ratnyi_master_q"),"Последовательные попадания: +3 п.п. критического шанса за удар, максимум +15."));
        m.put("ispolin",new Node("ispolin","khranitel",4,40,16,3,3,2,0,0,30,List.of("regen1"),List.of("druzhinnik_ispolin_a","druzhinnik_ispolin_b","druzhinnik_ispolin_p","druzhinnik_ispolin_q"),"+15% урона по крупным существам и боссам."));
        m.put("zastupnik",new Node("zastupnik","khranitel",4,40,14,1,4,2,0,0,30,List.of("resist1"),List.of("druzhinnik_zastupnik_a","druzhinnik_zastupnik_b","druzhinnik_zastupnik_p","druzhinnik_zastupnik_q"),"Пять блоков: 65% Воздаяния; щит изнашивается на 25% медленнее."));
        m.put("dushegub",new Node("dushegub","chernyi_vityaz",4,40,8,4,0,0,8,0,0,List.of(),List.of("druzhinnik_dushegub_a","druzhinnik_dushegub_b","druzhinnik_dushegub_p","druzhinnik_dushegub_q"),"Мор при ударе 40%; вампиризм по заражённым 8%; обычное лечение −30%."));
        m.put("tenevoi_voin",new Node("tenevoi_voin","chernyi_vityaz",4,40,6,4,0,0,0,10,0,List.of("night1"),List.of("druzhinnik_tenevoi_voin_a","druzhinnik_tenevoi_voin_b","druzhinnik_tenevoi_voin_p","druzhinnik_tenevoi_voin_q"),"Мор при ударе 35%; +20 п.п. крита по заражённым; прямой входящий урон +10%."));
        m.put("kostolom",new Node("kostolom","oskvernennyi_strazh",4,40,14,2,2,0,0,0,25,List.of("strength1"),List.of("druzhinnik_kostolom_a","druzhinnik_kostolom_b","druzhinnik_kostolom_p","druzhinnik_kostolom_q"),"Мор при ударе 35%; игнорирует 15% брони заражённых; естественная регенерация −35%."));
        m.put("strazh_mora",new Node("strazh_mora","oskvernennyi_strazh",4,40,14,2,3,0,0,0,30,List.of("resist1"),List.of("druzhinnik_strazh_mora_a","druzhinnik_strazh_mora_b","druzhinnik_strazh_mora_p","druzhinnik_strazh_mora_q"),"50% Мор при блоке; урон от заражённых −20%; естественная регенерация −40%."));
        m.put("velikii_voevoda",new Node("velikii_voevoda","voevoda",5,50,16,4,3,2,10,0,20,List.of("regen1"),List.of("druzhinnik_velikii_voevoda_a","druzhinnik_velikii_voevoda_b","druzhinnik_velikii_voevoda_p","druzhinnik_velikii_voevoda_q"),"Три блока: следующая атака +40%; критические удары восстанавливают 1 HP."));
        m.put("vladyka_rati",new Node("vladyka_rati","voevoda",5,50,14,3,3,2,0,0,25,List.of("resist1"),List.of("druzhinnik_vladyka_rati_a","druzhinnik_vladyka_rati_b","druzhinnik_vladyka_rati_p","druzhinnik_vladyka_rati_q"),"Игрок и союзники в 12 блоках +15% урона; союзники −10% входящего."));
        m.put("groza_rati",new Node("groza_rati","ratnyi_master",5,50,10,4,0,0,15,0,0,List.of("strength1"),List.of("druzhinnik_groza_rati_a","druzhinnik_groza_rati_b","druzhinnik_groza_rati_p","druzhinnik_groza_rati_q"),"Каждый пятый заряженный удар критический; критический урон +25%."));
        m.put("nebesnyi_vityaz",new Node("nebesnyi_vityaz","ratnyi_master",5,50,10,4,0,0,20,0,0,List.of("speed2"),List.of("druzhinnik_nebesnyi_vityaz_a","druzhinnik_nebesnyi_vityaz_b","druzhinnik_nebesnyi_vityaz_p","druzhinnik_nebesnyi_vityaz_q"),"10% уклонение; после него следующая атака +30%."));
        m.put("bogatyr",new Node("bogatyr","ispolin",5,50,20,4,4,3,0,0,50,List.of("strength1","regen1"),List.of("druzhinnik_bogatyr_a","druzhinnik_bogatyr_b","druzhinnik_bogatyr_p","druzhinnik_bogatyr_q"),"+20% урона по крупным и боссам; Сопротивление II при HP ниже 30% на 10 с, КД 90 с."));
        m.put("titan_zemli",new Node("titan_zemli","ispolin",5,50,24,3,5,4,0,-10,60,List.of("strength1","resist1"),List.of("druzhinnik_titan_zemli_a","druzhinnik_titan_zemli_b","druzhinnik_titan_zemli_p","druzhinnik_titan_zemli_q"),"Каждый четвёртый заряженный удар: волна на 30% урона."));
        m.put("nesokrushimyi",new Node("nesokrushimyi","zastupnik",5,50,16,2,8,5,0,-5,70,List.of("resist1","regen1"),List.of("druzhinnik_nesokrushimyi_a","druzhinnik_nesokrushimyi_b","druzhinnik_nesokrushimyi_p","druzhinnik_nesokrushimyi_q"),"Пять блоков: 80% Воздаяния; Сопротивление II при HP ниже 25% на 8 с, КД 90 с."));
        m.put("khranitel_rubezhei",new Node("khranitel_rubezhei","zastupnik",5,50,20,2,5,3,0,0,50,List.of("resist1"),List.of("druzhinnik_khranitel_rubezhei_a","druzhinnik_khranitel_rubezhei_b","druzhinnik_khranitel_rubezhei_p","druzhinnik_khranitel_rubezhei_q"),"Удержание позиции 3 с: область 6 блоков, замедление врагов, союзникам −20% урона."));
        m.put("zhnec_dush",new Node("zhnec_dush","dushegub",5,50,12,4,0,0,15,0,0,List.of("strength1","night1"),List.of("druzhinnik_zhnec_dush_a","druzhinnik_zhnec_dush_b","druzhinnik_zhnec_dush_p","druzhinnik_zhnec_dush_q"),"Мор 50%; вампиризм по заражённым 12%; Регенерация II после убийства на 6 с; обычное лечение −50%."));
        m.put("vestnik_smerti",new Node("vestnik_smerti","dushegub",5,50,10,5,0,0,10,0,0,List.of("strength1"),List.of("druzhinnik_vestnik_smerti_a","druzhinnik_vestnik_smerti_b","druzhinnik_vestnik_smerti_p","druzhinnik_vestnik_smerti_q"),"Мор 60%; урон по заражённым +25%, ещё +20% при HP цели ниже 25%; обычное лечение −40%."));
        m.put("klinok_navi",new Node("klinok_navi","tenevoi_voin",5,50,8,5,0,0,15,0,0,List.of("speed2","night1"),List.of("druzhinnik_klinok_navi_a","druzhinnik_klinok_navi_b","druzhinnik_klinok_navi_p","druzhinnik_klinok_navi_q"),"Мор 50%; +30 п.п. крита по заражённым, крит игнорирует 20% их брони; прямой входящий +20%."));
        m.put("vladyka_tenei",new Node("vladyka_tenei","tenevoi_voin",5,50,10,4,0,0,10,0,0,List.of("speed1","night1"),List.of("druzhinnik_vladyka_tenei_a","druzhinnik_vladyka_tenei_b","druzhinnik_vladyka_tenei_p","druzhinnik_vladyka_tenei_q"),"Мор 50%; каждая четвёртая атака заражённого — теневой повтор 40% урона; прямой входящий +15%."));
        m.put("pozhiratel_zhizni",new Node("pozhiratel_zhizni","kostolom",5,50,20,3,3,2,0,0,40,List.of("strength1"),List.of("druzhinnik_pozhiratel_zhizni_a","druzhinnik_pozhiratel_zhizni_b","druzhinnik_pozhiratel_zhizni_p","druzhinnik_pozhiratel_zhizni_q"),"Мор 60%; вампиризм 15%; убийство заражённого +3 HP; нет естественной регенерации, обычное лечение −50%."));
        m.put("proklyatyi_ispolin",new Node("proklyatyi_ispolin","kostolom",5,50,24,4,4,3,0,0,50,List.of("strength1","resist1"),List.of("druzhinnik_proklyatyi_ispolin_a","druzhinnik_proklyatyi_ispolin_b","druzhinnik_proklyatyi_ispolin_p","druzhinnik_proklyatyi_ispolin_q"),"Мор 50%; до +50% урона по заражённым при низком HP; Сила II ниже 25%; нет естественной регенерации, обычное лечение −35%."));
        m.put("voploshchenie_mora",new Node("voploshchenie_mora","strazh_mora",5,50,20,4,4,3,0,0,50,List.of("resist1","night1"),List.of("druzhinnik_voploshchenie_mora_a","druzhinnik_voploshchenie_mora_b","druzhinnik_voploshchenie_mora_p","druzhinnik_voploshchenie_mora_q"),"Мор 70%; до 5 заражённых в 10 блоках: +5% урона и −3% входящего за каждого; без заражённых лечение −60%."));
        m.put("predvestnik_pogibeli",new Node("predvestnik_pogibeli","strazh_mora",5,50,18,3,5,4,0,0,50,List.of("resist1","night1"),List.of("druzhinnik_predvestnik_pogibeli_a","druzhinnik_predvestnik_pogibeli_b","druzhinnik_predvestnik_pogibeli_p","druzhinnik_predvestnik_pogibeli_q"),"Мор 60% при ударе, гарантирован при блоке; урон от заражённых −30%; смерть распространяет Мор; нет естественной регенерации, лечение −30%."));
        ALL=Collections.unmodifiableMap(m);
    }
    public static boolean owns(CompoundTag d){return BASE.equals(d.getString("Base"));}
    public static Node current(CompoundTag d){return owns(d)?ALL.getOrDefault(d.getString(CURRENT),ALL.get(BASE)):null;}
    public static boolean skill(String id){return id.startsWith("druzhinnik_");}
    public static boolean available(CompoundTag d,String id){
        var node=current(d);
        return node==null?!skill(id):node.skills().contains(id);
    }
    public static List<Node> next(CompoundTag d){var n=current(d);return n==null?List.of():ALL.values().stream().filter(c->c.parent().equals(n.id())).toList();}
    public static boolean canAdvance(CompoundTag d,String id,boolean creative){
        var n=ALL.get(id);var c=current(d);
        return c!=null&&n!=null&&!n.id().equals(c.id())&&(creative||n.parent().equals(c.id())&&d.getInt("Level")>=n.level());
    }
    public static void initialize(CompoundTag d){
        if(!owns(d)||d.getInt(SCHEMA)==VERSION&&ALL.containsKey(d.getString(CURRENT)))return;
        d.putInt(SCHEMA,VERSION);
        for(String key:List.of("First","Second","Third","Fourth","Ultimate","WarriorCombat","Active0","Active1","Active2","Passive","Passive2"))d.remove(key);
        d.put("Ranks",new CompoundTag());
        d.put("Cooldowns",new CompoundTag());
        select(d,ALL.get(BASE));
    }
    public static void select(CompoundTag d,Node node){
        for(Node n:ALL.values())for(String id:n.skills())d.getCompound("Ranks").remove(id);
        d.putString(CURRENT,node.id());d.remove("WarriorCombat");d.remove("ClassDruzhinnikStanceUntil");d.remove("DruzhinnikHardeningHits");
        d.remove("Active2");d.remove("Ultimate");
        for(String key:List.of("First","Second","Third","Fourth"))d.remove(key);
        for(var ancestor=node;ancestor!=null&&ancestor.stage()>1;ancestor=ALL.get(ancestor.parent()))d.putString(List.of("","Base","First","Second","Third","Fourth").get(ancestor.stage()),ancestor.id());
        for(int i=0;i<4;i++){String id=node.skills().get(i);d.getCompound("Ranks").putInt(id,1);d.putString(SLOT_KEYS[i],id);}
    }
    static void registerSkills(Map<String,ClassDefinitions.Skill> m){
        add(m,"druzhinnik_secha","druzhinnik",true,1,240,0,3,1.25);
        add(m,"druzhinnik_stance","druzhinnik",true,1,600,100,0,0.15);
        add(m,"druzhinnik_hardening","druzhinnik",false,1,0,0,0,0);
        add(m,"druzhinnik_awareness","druzhinnik",false,1,0,0,0,0);
        add(m,"druzhinnik_vityaz_a","vityaz",true,10,240,0,4,1.5);
        add(m,"druzhinnik_vityaz_b","vityaz",true,10,700,160,0,0.25);
        add(m,"druzhinnik_vityaz_p","vityaz",false,10,0,0,0,0);
        add(m,"druzhinnik_vityaz_q","vityaz",false,10,0,0,0,0);
        add(m,"druzhinnik_strazh_a","strazh",true,10,280,0,3,1);
        add(m,"druzhinnik_strazh_b","strazh",true,10,700,160,0,0.25);
        add(m,"druzhinnik_strazh_p","strazh",false,10,0,0,0,0);
        add(m,"druzhinnik_strazh_q","strazh",false,10,0,0,0,0);
        add(m,"druzhinnik_ratoborets_a","ratoborets",true,25,320,0,3,2);
        add(m,"druzhinnik_ratoborets_b","ratoborets",true,25,800,200,0,0.2);
        add(m,"druzhinnik_ratoborets_p","ratoborets",false,25,0,0,0,0);
        add(m,"druzhinnik_ratoborets_q","ratoborets",false,25,0,0,0,0);
        add(m,"druzhinnik_khranitel_a","khranitel",true,25,320,0,3,1.4);
        add(m,"druzhinnik_khranitel_b","khranitel",true,25,900,160,4,0.2);
        add(m,"druzhinnik_khranitel_p","khranitel",false,25,0,0,0,0);
        add(m,"druzhinnik_khranitel_q","khranitel",false,25,0,0,0,0);
        add(m,"druzhinnik_chernyi_vityaz_a","chernyi_vityaz",true,25,300,0,3,1.4);
        add(m,"druzhinnik_chernyi_vityaz_b","chernyi_vityaz",true,25,600,0,4,0.8);
        add(m,"druzhinnik_chernyi_vityaz_p","chernyi_vityaz",false,25,0,0,0,0);
        add(m,"druzhinnik_chernyi_vityaz_q","chernyi_vityaz",false,25,0,0,0,0);
        add(m,"druzhinnik_oskvernennyi_strazh_a","oskvernennyi_strazh",true,25,500,0,5,1.2);
        add(m,"druzhinnik_oskvernennyi_strazh_b","oskvernennyi_strazh",true,25,800,160,0,0.2);
        add(m,"druzhinnik_oskvernennyi_strazh_p","oskvernennyi_strazh",false,25,0,0,0,0);
        add(m,"druzhinnik_oskvernennyi_strazh_q","oskvernennyi_strazh",false,25,0,0,0,0);
        add(m,"druzhinnik_voevoda_a","voevoda",true,40,800,240,0,0.3);
        add(m,"druzhinnik_voevoda_b","voevoda",true,40,800,200,8,0.15);
        add(m,"druzhinnik_voevoda_p","voevoda",false,40,0,0,0,0);
        add(m,"druzhinnik_voevoda_q","voevoda",false,40,0,0,0,0);
        add(m,"druzhinnik_ratnyi_master_a","ratnyi_master",true,40,400,0,12,0.45);
        add(m,"druzhinnik_ratnyi_master_b","ratnyi_master",true,40,900,200,0,0.4);
        add(m,"druzhinnik_ratnyi_master_p","ratnyi_master",false,40,0,0,0,0);
        add(m,"druzhinnik_ratnyi_master_q","ratnyi_master",false,40,0,0,0,0);
        add(m,"druzhinnik_ispolin_a","ispolin",true,40,400,0,5,1.4);
        add(m,"druzhinnik_ispolin_b","ispolin",true,40,800,200,0,0.25);
        add(m,"druzhinnik_ispolin_p","ispolin",false,40,0,0,0,0);
        add(m,"druzhinnik_ispolin_q","ispolin",false,40,0,0,0,0);
        add(m,"druzhinnik_zastupnik_a","zastupnik",true,40,900,200,5,0.25);
        add(m,"druzhinnik_zastupnik_b","zastupnik",true,40,400,0,4,1.3);
        add(m,"druzhinnik_zastupnik_p","zastupnik",false,40,0,0,0,0);
        add(m,"druzhinnik_zastupnik_q","zastupnik",false,40,0,0,0,0);
        add(m,"druzhinnik_dushegub_a","dushegub",true,40,700,0,5,1);
        add(m,"druzhinnik_dushegub_b","dushegub",true,40,900,200,0,0.15);
        add(m,"druzhinnik_dushegub_p","dushegub",false,40,0,0,0,0);
        add(m,"druzhinnik_dushegub_q","dushegub",false,40,0,0,0,0);
        add(m,"druzhinnik_tenevoi_voin_a","tenevoi_voin",true,40,340,0,8,1.5);
        add(m,"druzhinnik_tenevoi_voin_b","tenevoi_voin",true,40,400,0,12,0.5);
        add(m,"druzhinnik_tenevoi_voin_p","tenevoi_voin",false,40,0,0,0,0);
        add(m,"druzhinnik_tenevoi_voin_q","tenevoi_voin",false,40,0,0,0,0);
        add(m,"druzhinnik_kostolom_a","kostolom",true,40,320,120,4,1.5);
        add(m,"druzhinnik_kostolom_b","kostolom",true,40,800,160,0,0.35);
        add(m,"druzhinnik_kostolom_p","kostolom",false,40,0,0,0,0);
        add(m,"druzhinnik_kostolom_q","kostolom",false,40,0,0,0,0);
        add(m,"druzhinnik_strazh_mora_a","strazh_mora",true,40,800,200,5,0.4);
        add(m,"druzhinnik_strazh_mora_b","strazh_mora",true,40,900,200,0,0.2);
        add(m,"druzhinnik_strazh_mora_p","strazh_mora",false,40,0,0,0,0);
        add(m,"druzhinnik_strazh_mora_q","strazh_mora",false,40,0,0,0,0);
        add(m,"druzhinnik_velikii_voevoda_a","velikii_voevoda",true,50,1100,300,0,0.45);
        add(m,"druzhinnik_velikii_voevoda_b","velikii_voevoda",true,50,800,200,0,0.25);
        add(m,"druzhinnik_velikii_voevoda_p","velikii_voevoda",false,50,0,0,0,0);
        add(m,"druzhinnik_velikii_voevoda_q","velikii_voevoda",false,50,0,0,0,0);
        add(m,"druzhinnik_vladyka_rati_a","vladyka_rati",true,50,1200,600,0,0.5);
        add(m,"druzhinnik_vladyka_rati_b","vladyka_rati",true,50,900,240,12,0.2);
        add(m,"druzhinnik_vladyka_rati_p","vladyka_rati",false,50,0,0,0,0);
        add(m,"druzhinnik_vladyka_rati_q","vladyka_rati",false,50,0,0,0,0);
        add(m,"druzhinnik_groza_rati_a","groza_rati",true,50,500,0,14,0.45);
        add(m,"druzhinnik_groza_rati_b","groza_rati",true,50,1100,240,0,0.5);
        add(m,"druzhinnik_groza_rati_p","groza_rati",false,50,0,0,0,0);
        add(m,"druzhinnik_groza_rati_q","groza_rati",false,50,0,0,0,0);
        add(m,"druzhinnik_nebesnyi_vityaz_a","nebesnyi_vityaz",true,50,500,0,8,1.2);
        add(m,"druzhinnik_nebesnyi_vityaz_b","nebesnyi_vityaz",true,50,1100,300,0,0.4);
        add(m,"druzhinnik_nebesnyi_vityaz_p","nebesnyi_vityaz",false,50,0,0,0,0);
        add(m,"druzhinnik_nebesnyi_vityaz_q","nebesnyi_vityaz",false,50,0,0,0,0);
        add(m,"druzhinnik_bogatyr_a","bogatyr",true,50,500,0,6,1.8);
        add(m,"druzhinnik_bogatyr_b","bogatyr",true,50,1000,300,0,0.4);
        add(m,"druzhinnik_bogatyr_p","bogatyr",false,50,0,0,0,0);
        add(m,"druzhinnik_bogatyr_q","bogatyr",false,50,0,0,0,0);
        add(m,"druzhinnik_titan_zemli_a","titan_zemli",true,50,600,0,6,1.3);
        add(m,"druzhinnik_titan_zemli_b","titan_zemli",true,50,900,0,7,1.6);
        add(m,"druzhinnik_titan_zemli_p","titan_zemli",false,50,0,0,0,0);
        add(m,"druzhinnik_titan_zemli_q","titan_zemli",false,50,0,0,0,0);
        add(m,"druzhinnik_nesokrushimyi_a","nesokrushimyi",true,50,1100,200,0,0.45);
        add(m,"druzhinnik_nesokrushimyi_b","nesokrushimyi",true,50,400,0,4,1.5);
        add(m,"druzhinnik_nesokrushimyi_p","nesokrushimyi",false,50,0,0,0,0);
        add(m,"druzhinnik_nesokrushimyi_q","nesokrushimyi",false,50,0,0,0,0);
        add(m,"druzhinnik_khranitel_rubezhei_a","khranitel_rubezhei",true,50,1000,240,7,0.3);
        add(m,"druzhinnik_khranitel_rubezhei_b","khranitel_rubezhei",true,50,1100,300,0,0.3);
        add(m,"druzhinnik_khranitel_rubezhei_p","khranitel_rubezhei",false,50,0,0,0,0);
        add(m,"druzhinnik_khranitel_rubezhei_q","khranitel_rubezhei",false,50,0,0,0,0);
        add(m,"druzhinnik_zhnec_dush_a","zhnec_dush",true,50,600,0,6,1);
        add(m,"druzhinnik_zhnec_dush_b","zhnec_dush",true,50,600,0,10,1.5);
        add(m,"druzhinnik_zhnec_dush_p","zhnec_dush",false,50,0,0,0,0);
        add(m,"druzhinnik_zhnec_dush_q","zhnec_dush",false,50,0,0,0,0);
        add(m,"druzhinnik_vestnik_smerti_a","vestnik_smerti",true,50,400,0,5,1.8);
        add(m,"druzhinnik_vestnik_smerti_b","vestnik_smerti",true,50,700,200,10,0.25);
        add(m,"druzhinnik_vestnik_smerti_p","vestnik_smerti",false,50,0,0,0,0);
        add(m,"druzhinnik_vestnik_smerti_q","vestnik_smerti",false,50,0,0,0,0);
        add(m,"druzhinnik_klinok_navi_a","klinok_navi",true,50,440,0,5,1.5);
        add(m,"druzhinnik_klinok_navi_b","klinok_navi",true,50,500,0,10,1.2);
        add(m,"druzhinnik_klinok_navi_p","klinok_navi",false,50,0,0,0,0);
        add(m,"druzhinnik_klinok_navi_q","klinok_navi",false,50,0,0,0,0);
        add(m,"druzhinnik_vladyka_tenei_a","vladyka_tenei",true,50,1200,300,0,0.4);
        add(m,"druzhinnik_vladyka_tenei_b","vladyka_tenei",true,50,900,200,0,0.3);
        add(m,"druzhinnik_vladyka_tenei_p","vladyka_tenei",false,50,0,0,0,0);
        add(m,"druzhinnik_vladyka_tenei_q","vladyka_tenei",false,50,0,0,0,0);
        add(m,"druzhinnik_pozhiratel_zhizni_a","pozhiratel_zhizni",true,50,600,0,6,1.2);
        add(m,"druzhinnik_pozhiratel_zhizni_b","pozhiratel_zhizni",true,50,900,240,0,0.2);
        add(m,"druzhinnik_pozhiratel_zhizni_p","pozhiratel_zhizni",false,50,0,0,0,0);
        add(m,"druzhinnik_pozhiratel_zhizni_q","pozhiratel_zhizni",false,50,0,0,0,0);
        add(m,"druzhinnik_proklyatyi_ispolin_a","proklyatyi_ispolin",true,50,400,0,5,1.6);
        add(m,"druzhinnik_proklyatyi_ispolin_b","proklyatyi_ispolin",true,50,1100,200,0,0.55);
        add(m,"druzhinnik_proklyatyi_ispolin_p","proklyatyi_ispolin",false,50,0,0,0,0);
        add(m,"druzhinnik_proklyatyi_ispolin_q","proklyatyi_ispolin",false,50,0,0,0,0);
        add(m,"druzhinnik_voploshchenie_mora_a","voploshchenie_mora",true,50,1200,240,0,0.35);
        add(m,"druzhinnik_voploshchenie_mora_b","voploshchenie_mora",true,50,500,0,6,1.5);
        add(m,"druzhinnik_voploshchenie_mora_p","voploshchenie_mora",false,50,0,0,0,0);
        add(m,"druzhinnik_voploshchenie_mora_q","voploshchenie_mora",false,50,0,0,0,0);
        add(m,"druzhinnik_predvestnik_pogibeli_a","predvestnik_pogibeli",true,50,1000,240,8,0.3);
        add(m,"druzhinnik_predvestnik_pogibeli_b","predvestnik_pogibeli",true,50,600,0,8,1.5);
        add(m,"druzhinnik_predvestnik_pogibeli_p","predvestnik_pogibeli",false,50,0,0,0,0);
        add(m,"druzhinnik_predvestnik_pogibeli_q","predvestnik_pogibeli",false,50,0,0,0,0);
    }
    private static void add(Map<String,ClassDefinitions.Skill> m,String id,String branch,boolean active,int level,int cd,int duration,double range,double power){
        m.put(id,new ClassDefinitions.Skill(id,BASE,active?ClassDefinitions.Kind.ACTIVE:ClassDefinitions.Kind.PASSIVE,level,"",0,branch,new int[]{cd,cd,cd},new int[]{duration,duration,duration},new double[]{range,range,range},new double[]{power,power,power}));
    }
    static void registerBranches(Map<String,ClassDefinitions.Branch> m){
        for(Node n:ALL.values())if(n.stage()>1)m.put(n.id(),new ClassDefinitions.Branch(n.id(),n.parent(),BASE,n.level(),n.skills().getFirst(),1));
    }
    private DruzhinnikClasses(){}
    public static int iconIndex(String skill){int i=0;for(Node node:ALL.values())for(String id:node.skills()){if(id.equals(skill))return i;i++;}return -1;}
}
