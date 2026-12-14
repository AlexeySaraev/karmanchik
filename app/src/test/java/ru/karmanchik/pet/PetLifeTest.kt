package ru.karmanchik.pet

import org.junit.Assert.*
import org.junit.Test

class PetLifeTest {
 private val hour=3_600_000L
 private val now=1_800_000_000_000L
 private fun pet()=PetLife.hatch(Species.MISO,"  Мисо  ",now)
 @Test fun allFourPetsAreDistinctAndNameIsBounded(){
  assertEquals(4,Species.entries.map{it.art}.distinct().size)
  assertEquals("Мисо",pet().name)
  assertEquals("Бип",PetLife.hatch(Species.BIP," ",now).name)
  assertEquals(18,PetLife.hatch(Species.BLOB,"а".repeat(90),now).name.length)
 }
 @Test fun elapsedTimeStatsOfflineNeverGrowWhileAwake(){
  val p=pet()
  val next=PetLife.advance(p,now+2*hour)
  assertEquals(73.2,next.fed,.0001);assertEquals(78.0,next.energy,.0001)
  assertEquals(now+2*hour,next.touched)
  assertEquals(next,PetLife.advance(next,now-hour))
 }
 @Test fun sleepHealsAndAutomaticallyEndsOnceRested(){
  val p=pet().copy(energy=44.0)
  val sleep=PetLife.care(p,Care.SLEEP,now)
  assertTrue(sleep.sleeping)
  val mid=PetLife.advance(sleep,now+2*hour)
  assertEquals(72.0,mid.energy,.001)
  assertTrue(mid.sleeping)
  val end=PetLife.advance(sleep,now+5*hour)
  assertEquals(97.0,end.energy,.001)
  assertFalse(end.sleeping)
 }
 @Test fun foodAndCleaningImproveOnlyNeededStats(){
  val p=PetLife.care(pet(),Care.FEED,now)
  assertEquals(100.0,p.fed,.001);assertEquals(3,p.xp)
  assertEquals(p,PetLife.care(p,Care.FEED,now))
  val clean=PetLife.care(p,Care.WASH,now)
  assertEquals(100.0,clean.clean,.001);assertEquals(6,clean.xp)
 }
 @Test fun sleepingPetCannotPlayOrGainRewards(){
  val p=PetLife.care(pet(),Care.SLEEP,now)
  for(action in listOf(Care.FEED,Care.WASH,Care.PLAY))assertEquals(p,PetLife.care(p,action,now))
  assertEquals(p,PetLife.game(p,25,now))
 }
 @Test fun growthAndHighScoreAreBoundedAndDeterministic(){
  val p=pet().copy(xp=38,high=24)
  val next=PetLife.game(p,9,now)
  assertEquals("Подросток",next.stage);assertEquals(24,next.high)
  val improved=PetLife.game(next.copy(xp=99),100000,now)
  assertEquals("Взрослый",improved.stage);assertEquals(30,improved.high)
  assertEquals(improved,PetLife.game(improved,0,now))
 }
 @Test fun longAbsenceDoesNotErasePetOrCreateNegativeMeters(){
  val p=pet()
  val late=PetLife.advance(p,now+50*24*hour)
  assertEquals(p.name,late.name);assertEquals(p.species,late.species)
  for(x in listOf(late.fed,late.clean,late.mood,late.energy))assertTrue(x in 0.0..100.0)
  assertEquals(51,late.days)
 }
}
