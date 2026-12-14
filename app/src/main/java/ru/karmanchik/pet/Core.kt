package ru.karmanchik.pet

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class Species(val title:String,val kind:String,val line:String,val art:Int){
    MISO("Мисо","Звёздный кот","Мурлыкает, когда рядом хорошо.",0),
    BLOB("Буль","Лунная капля","Собирает самые смешные рожицы.",1),
    FOXY("Искра","Солнечный лис","Верит: в каждом дне есть приключение.",2),
    BIP("Бип","Карманный робот","Считает котлеты и нежные слова.",3)
}
enum class Personality(val title:String,val greeting:String){
    PLAYFUL("Непоседа","Ура! Поиграем?"), SLEEPY("Соня","М-м… привет!")
}
enum class Care { FEED, WASH, PLAY, SLEEP }

data class Pet(val species:Species,val name:String,val fed:Double=82.0,val clean:Double=90.0,val mood:Double=75.0,
    val energy:Double=84.0,val xp:Int=0,val since:Long,val touched:Long=since,val sleeping:Boolean=false,val high:Int=0,
    val gains:Int=0,val played:Int=0,val rested:Int=0,val personality:Personality?=null){
    val stage get()=when { xp>=100->"Взрослый";xp>=40->"Подросток";else->"Малыш" }
    val happy get()=((fed+clean+mood+energy)/4).roundToInt()
    val days get()=((touched-since).coerceAtLeast(0)/86_400_000L+1).toInt().coerceIn(1,9999)
}
object PetLife {
    private const val HOUR=3_600_000L
    fun hatch(species:Species,raw:String,now:Long)=Pet(species,raw.trim().take(18).ifBlank{species.title},since=now)
    private fun cap(v:Double)=v.coerceIn(0.0,100.0)
    fun advance(p:Pet,now:Long):Pet {
        if(now<=p.touched)return p
        val h=((now-p.touched).coerceAtMost(7L*24*HOUR))/HOUR.toDouble()
        val asleep=if(p.sleeping) min(h,(100-p.energy)/14) else 0.0
        val awake=h-asleep
        return p.copy(touched=now,
            fed=cap(p.fed-awake*4.4-asleep*1.6),clean=cap(p.clean-awake*3.1-asleep*.8),
            mood=cap(p.mood-awake*2.35),energy=cap(p.energy+asleep*14-awake*3.0),
            sleeping=p.sleeping&&awake==0.0&&p.energy+asleep*14<99.99)
    }
    private fun record(p:Pet,play:Boolean):Pet {
        val played=(p.played+if(play)1 else 0).coerceAtMost(99999)
        val rested=(p.rested+if(play)0 else 1).coerceAtMost(99999)
        val type=p.personality?:when {
            played>=3&&played-rested>=2->Personality.PLAYFUL
            rested>=3&&rested-played>=2->Personality.SLEEPY
            else->null
        }
        return p.copy(played=played,rested=rested,personality=type)
    }
    fun care(old:Pet,act:Care,now:Long):Pet {
        val p=advance(old,now)
        val changed=when(act){
            Care.SLEEP->if(p.sleeping||p.energy<100)p.copy(sleeping=!p.sleeping)else p
            Care.FEED->if(p.sleeping||p.fed>=99.5)p else p.copy(fed=cap(p.fed+22),clean=cap(p.clean-1),xp=(p.xp+3).coerceAtMost(99999))
            Care.WASH->if(p.sleeping||p.clean>=99.5)p else p.copy(clean=cap(p.clean+30),mood=cap(p.mood+2),xp=(p.xp+3).coerceAtMost(99999))
            Care.PLAY->if(p.sleeping||p.energy<8||p.mood>=99.5)p else p.copy(mood=cap(p.mood+18),energy=cap(p.energy-5),xp=(p.xp+4).coerceAtMost(99999))
        }
        // Display animation is not part of game time or power.
        if(changed==p)return p
        val updated=changed.copy(gains=(p.gains+1).coerceAtMost(99999))
        return when{
            act==Care.PLAY->record(updated,true)
            act==Care.SLEEP&&updated.sleeping->record(updated,false)
            else->updated
        }
    }
    fun game(old:Pet,score:Int,now:Long):Pet {
        val p=advance(old,now);if(p.sleeping||score<=0||p.energy<8)return p
        val n=score.coerceIn(1,30)
        return record(p.copy(high=max(p.high,n),mood=cap(p.mood+10+n/2.0),energy=cap(p.energy-4),
            xp=(p.xp+min(12,n+2)).coerceAtMost(99999),gains=(p.gains+1).coerceAtMost(99999)),true)
    }
}
