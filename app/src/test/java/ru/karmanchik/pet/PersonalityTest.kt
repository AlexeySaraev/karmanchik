package ru.karmanchik.pet

import org.junit.Assert.*
import org.junit.Test

class PersonalityTest {
    private val now = 1000L
    private fun pet() = PetLife.hatch(Species.MISO, "", now)

    @Test fun classicStateStartsUnformed() {
        val old = Pet(Species.MISO, "Мисо", since=now, xp=100)
        assertNull(old.personality)
        assertEquals(0, old.played)
        assertEquals(0, old.rested)
        assertEquals("Взрослый", old.stage)
    }

    @Test fun playAndStarRewardBuildPlayfulWithoutCreditingRejectedActions() {
        var p = pet()
        repeat(2) { p=PetLife.care(p,Care.PLAY,now) }
        assertNull(p.personality)
        assertEquals(2, p.played)
        assertEquals(p, PetLife.care(p,Care.PLAY,now))
        assertEquals(p, PetLife.game(p,0,now))
        p=PetLife.game(p,1,now)
        assertEquals(Personality.PLAYFUL,p.personality)
        assertEquals(3,p.played)
    }

    @Test fun bedtimesNotWakeUpsBuildSleepyAndPersonalityDoesNotFlip() {
        var p = pet()
        repeat(3) {
            p=PetLife.care(p,Care.SLEEP,now)
            assertTrue(p.sleeping)
            p=PetLife.care(p,Care.SLEEP,now)
            assertFalse(p.sleeping)
        }
        assertEquals(3,p.rested)
        assertEquals(Personality.SLEEPY,p.personality)
        repeat(8) { p=PetLife.game(p,1,now) }
        assertEquals(Personality.SLEEPY,p.personality)
    }

    @Test fun closeCountsDoNotLockUntilThereIsALead() {
        val balanced = pet().copy(played=3,rested=2)
        val p = PetLife.care(balanced,Care.SLEEP,now)
        assertEquals(3,p.rested)
        assertNull(p.personality)
    }
}
