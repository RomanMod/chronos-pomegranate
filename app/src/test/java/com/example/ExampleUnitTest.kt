package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun chakraStandardCurve_expandsContractsSlightlyThenFinishesInhaleContinuously() {
    val p1 = 0.8f
    val p2 = 0.8f

    val s0Start = computeChakraScaleFraction(0, 0f, p1, p2, mirrorMode = false)
    val s0End = computeChakraScaleFraction(0, 1f, p1, p2, mirrorMode = false)
    val s1Start = computeChakraScaleFraction(1, 0f, p1, p2, mirrorMode = false)
    val s1Early = computeChakraScaleFraction(1, 0.1f, p1, p2, mirrorMode = false)
    val s1Mid = computeChakraScaleFraction(1, 0.5f, p1, p2, mirrorMode = false)
    val s1End = computeChakraScaleFraction(1, 1f, p1, p2, mirrorMode = false)
    val s2Start = computeChakraScaleFraction(2, 0f, p1, p2, mirrorMode = false)
    val s2End = computeChakraScaleFraction(2, 1f, p1, p2, mirrorMode = false)
    val s3Start = computeChakraScaleFraction(3, 0f, p1, p2, mirrorMode = false)
    val s3End = computeChakraScaleFraction(3, 1f, p1, p2, mirrorMode = false)

    assertEquals(0f, s0Start, 1e-5f)
    assertEquals(0.5f, s0End, 1e-5f)
    // Seamless boundary & gentle smooth backward contraction during transition phase 1
    assertEquals(s0End, s1Start, 1e-5f)
    assertTrue("Phase 1 midpoint must contract gently below peak of Inhale 1", s1Mid < s1Start)
    assertTrue("Phase 1 end must contract below midpoint", s1End < s1Mid)
    // Smooth cosine easing starts slowly near turnaround rather than jerking
    val earlyDrop = s1Start - s1Early
    val totalDrop = s1Start - s1End
    assertTrue("Recoil must ease in smoothly (<5% of total drop in first 10% of phase)", earlyDrop < totalDrop * 0.05f)
    assertTrue("Recoil depth should remain gentle (>= 0.40)", s1End >= 0.40f)
    // Seamless start of Inhale 2 rising to full expansion (1.0)
    assertEquals(s1End, s2Start, 1e-5f)
    assertEquals(1f, s2End, 1e-5f)
    assertEquals(1f, s3Start, 1e-5f)
    assertEquals(0f, s3End, 1e-5f)
  }

  @Test
  fun chakraMirrorCurve_reboundsSlightlyBetweenSplitExhalesContinuously() {
    val p1 = 0.8f
    val p2 = 0.8f

    val s0Start = computeChakraScaleFraction(0, 0f, p1, p2, mirrorMode = true)
    val s0End = computeChakraScaleFraction(0, 1f, p1, p2, mirrorMode = true)
    val s1Start = computeChakraScaleFraction(1, 0f, p1, p2, mirrorMode = true)
    val s1End = computeChakraScaleFraction(1, 1f, p1, p2, mirrorMode = true)
    val s2Start = computeChakraScaleFraction(2, 0f, p1, p2, mirrorMode = true)
    val s2Mid = computeChakraScaleFraction(2, 0.5f, p1, p2, mirrorMode = true)
    val s2End = computeChakraScaleFraction(2, 1f, p1, p2, mirrorMode = true)
    val s3Start = computeChakraScaleFraction(3, 0f, p1, p2, mirrorMode = true)
    val s3End = computeChakraScaleFraction(3, 1f, p1, p2, mirrorMode = true)

    assertEquals(0f, s0Start, 1e-5f)
    assertEquals(1f, s0End, 1e-5f)
    assertEquals(1f, s1Start, 1e-5f)
    assertEquals(0.5f, s1End, 1e-5f)
    // Seamless boundary & gentle upward mirror rebound during transition phase 2
    assertEquals(s1End, s2Start, 1e-5f)
    assertTrue("Mirror phase 2 midpoint must rebound gently upward", s2Mid > s2Start)
    assertTrue("Mirror phase 2 end must exceed midpoint", s2End > s2Mid)
    assertTrue("Mirror phase 2 rebound should remain gentle (<= 0.60)", s2End <= 0.60f)
    // Seamless start of Exhale 2 dropping to 0.0
    assertEquals(s2End, s3Start, 1e-5f)
    assertEquals(0f, s3End, 1e-5f)
  }

  @Test
  fun chakraChimeTriggers_playOnSecondInhaleAndSecondExhaleRespectingSettings() {
    // Standard mode: Inhale 1 (0) and Inhale 2 / довдох (2) trigger on BOTH or INHALE_ONLY
    assertTrue(shouldPlayChakraTransitionChime(0, mirrorMode = false, soundEnabled = true, ChimeTriggerCondition.BOTH))
    assertFalse(shouldPlayChakraTransitionChime(1, mirrorMode = false, soundEnabled = true, ChimeTriggerCondition.BOTH))
    assertTrue(shouldPlayChakraTransitionChime(2, mirrorMode = false, soundEnabled = true, ChimeTriggerCondition.BOTH))
    assertTrue(shouldPlayChakraTransitionChime(3, mirrorMode = false, soundEnabled = true, ChimeTriggerCondition.BOTH))

    assertTrue(shouldPlayChakraTransitionChime(2, mirrorMode = false, soundEnabled = true, ChimeTriggerCondition.INHALE_ONLY))
    assertFalse(shouldPlayChakraTransitionChime(2, mirrorMode = false, soundEnabled = true, ChimeTriggerCondition.EXHALE_ONLY))
    assertFalse(shouldPlayChakraTransitionChime(2, mirrorMode = false, soundEnabled = false, ChimeTriggerCondition.BOTH))

    // Mirror mode: Exhale 1 (1) and Exhale 2 / довыдох (3) trigger on BOTH or EXHALE_ONLY
    assertTrue(shouldPlayChakraTransitionChime(0, mirrorMode = true, soundEnabled = true, ChimeTriggerCondition.BOTH))
    assertTrue(shouldPlayChakraTransitionChime(1, mirrorMode = true, soundEnabled = true, ChimeTriggerCondition.EXHALE_ONLY))
    assertFalse(shouldPlayChakraTransitionChime(2, mirrorMode = true, soundEnabled = true, ChimeTriggerCondition.BOTH))
    assertTrue(shouldPlayChakraTransitionChime(3, mirrorMode = true, soundEnabled = true, ChimeTriggerCondition.EXHALE_ONLY))
    assertFalse(shouldPlayChakraTransitionChime(3, mirrorMode = true, soundEnabled = true, ChimeTriggerCondition.INHALE_ONLY))
  }

  @Test
  fun defaultAwarenessReminders_includeHandsAndDialogueWithRandomHourlyAndAllSensoryFlags() {
    val now = 1_700_000_000_000L
    val defaults = defaultAwarenessReminders(now)
    assertEquals(2, defaults.size)

    val hands = defaults[0]
    assertTrue(hands.message.contains("Посмотри на руки."))
    assertTrue(hands.message.contains("Посмотри на окружающее пространство."))
    assertEquals(ReminderScheduleMode.RANDOM, hands.scheduleMode)
    assertEquals(3600, hands.randomMaxSec)
    assertEquals(10, hands.displayDurationSec)
    assertTrue(hands.vibrationEnabled && hands.screenFlashEnabled && hands.soundEnabled && hands.melodyEnabled && hands.flashlightEnabled)

    val dialogue = defaults[1]
    assertEquals("Останови внутренний диалог", dialogue.message)
    assertEquals(ReminderScheduleMode.RANDOM, dialogue.scheduleMode)
    assertEquals(3600, dialogue.randomMaxSec)
    assertEquals(10, dialogue.displayDurationSec)
    assertTrue(dialogue.vibrationEnabled && dialogue.screenFlashEnabled && dialogue.soundEnabled && dialogue.melodyEnabled && dialogue.flashlightEnabled)
  }

  @Test
  fun reminderSchedulingAndJsonRoundtrip_preserveFixedAndRandomBounds() {
    val fixed = AwarenessReminder(
      id = "r_fixed",
      message = "Осознанность",
      scheduleMode = ReminderScheduleMode.FIXED,
      fixedIntervalSec = 1200,
      displayDurationSec = 15,
      flashlightEnabled = false
    )
    assertEquals(1_200_000L, computeNextReminderDelayMs(fixed, randomFraction = 0.5f))

    val random = AwarenessReminder(
      id = "r_random",
      message = "Стоп диалог",
      scheduleMode = ReminderScheduleMode.RANDOM,
      randomMinSec = 300,
      randomMaxSec = 3600,
      displayDurationSec = 10,
      melodyEnabled = false
    )
    assertEquals(300_000L, computeNextReminderDelayMs(random, randomFraction = 0f))
    assertEquals(3_600_000L, computeNextReminderDelayMs(random, randomFraction = 1f))
  }

  @Test
  fun evaluateReminderTick_sequentialWithPauseDefersSecondUntilCooldownElapsed() {
    val r1 = AwarenessReminder(id = "r1", message = "One", displayDurationSec = 10, nextTriggerAtMs = 10_000L)
    val r2 = AwarenessReminder(id = "r2", message = "Two", displayDurationSec = 10, nextTriggerAtMs = 10_000L)
    val config = ReminderBehaviorConfig(
      collisionMode = ReminderCollisionMode.SEQUENTIAL,
      minPauseBetweenSec = 120
    )

    // Both due at t=10_000 -> only r1 triggers
    val step1 = evaluateReminderTick(listOf(r1, r2), null, 0L, config, nowMs = 10_000L) { 3_600_000L }
    assertNotNull(step1.activePopup)
    assertEquals(listOf("r1"), step1.activePopup!!.reminders.map { it.id })
    assertEquals(20_000L, step1.activePopup!!.expiresAtMs)

    // r1 expires at t=20_000 -> popup closes, lastPopupEndedAtMs=20_000, r2 must wait 120s
    val step2 = evaluateReminderTick(step1.reminders, step1.activePopup, step1.lastPopupEndedAtMs, config, nowMs = 20_000L) { 3_600_000L }
    assertNull(step2.activePopup)
    assertEquals(20_000L, step2.lastPopupEndedAtMs)

    // Still inside 120s pause at t=80_000 -> r2 does not fire yet
    val step3 = evaluateReminderTick(step2.reminders, null, step2.lastPopupEndedAtMs, config, nowMs = 80_000L) { 3_600_000L }
    assertNull(step3.activePopup)

    // Pause elapsed at t=140_000 -> r2 triggers now
    val step4 = evaluateReminderTick(step3.reminders, null, step3.lastPopupEndedAtMs, config, nowMs = 140_000L) { 3_600_000L }
    assertNotNull(step4.activePopup)
    assertEquals(listOf("r2"), step4.activePopup!!.reminders.map { it.id })
  }

  @Test
  fun evaluateReminderTick_combinedModeBundlesDueRemindersInSinglePopup() {
    val r1 = AwarenessReminder(id = "r1", message = "One", displayDurationSec = 10, nextTriggerAtMs = 10_000L)
    val r2 = AwarenessReminder(id = "r2", message = "Two", displayDurationSec = 25, nextTriggerAtMs = 10_000L)
    val config = ReminderBehaviorConfig(
      collisionMode = ReminderCollisionMode.COMBINED,
      minPauseBetweenSec = 60
    )

    val outcome = evaluateReminderTick(listOf(r1, r2), null, 0L, config, nowMs = 10_000L) { 3_600_000L }
    assertNotNull(outcome.activePopup)
    assertEquals(listOf("r1", "r2"), outcome.activePopup!!.reminders.map { it.id })
    assertEquals(25, outcome.activePopup!!.displayDurationSec)
    assertEquals(35_000L, outcome.activePopup!!.expiresAtMs)
    assertEquals(3_610_000L, outcome.reminders[0].nextTriggerAtMs)
    assertEquals(3_610_000L, outcome.reminders[1].nextTriggerAtMs)
  }

  @Test
  fun reminderColors_assignDistinctColorsToDefaultsAndNewReminders() {
    val defaults = defaultAwarenessReminders(1_700_000_000_000L)
    assertEquals(ReminderAccentColor.GOLD, defaults[0].accentColor)
    assertEquals(ReminderAccentColor.VIOLET, defaults[1].accentColor)
    assertNotEquals(defaults[0].accentColor, defaults[1].accentColor)

    val nextColor = nextDistinctReminderColor(defaults)
    assertFalse(defaults.any { it.accentColor == nextColor })
  }

  @Test
  fun playButtonFeedback_emitsOnlyOnStartAndResumeTransitions() {
    val vm = ChronosViewModel()
    assertEquals(0, vm.lastPlayFeedbackCount.value)

    // Stopwatch Play -> emits once; duplicate Start -> ignored; Pause -> no emission
    vm.startStopwatch()
    assertEquals(1, vm.lastPlayFeedbackCount.value)
    vm.startStopwatch()
    assertEquals(1, vm.lastPlayFeedbackCount.value)
    vm.pauseStopwatch()
    assertEquals(1, vm.lastPlayFeedbackCount.value)

    // Timer Play -> emits once
    vm.startTimer()
    assertEquals(2, vm.lastPlayFeedbackCount.value)
    vm.pauseTimer()
    assertEquals(2, vm.lastPlayFeedbackCount.value)

    // Meditation Start, Pause (no emission), Resume (emits once), Stop (no emission)
    vm.setMeditationPlaying(true)
    assertEquals(3, vm.lastPlayFeedbackCount.value)
    vm.setMeditationPaused(true)
    assertEquals(3, vm.lastPlayFeedbackCount.value)
    vm.setMeditationPaused(false)
    assertEquals(4, vm.lastPlayFeedbackCount.value)
    vm.toggleMeditationPaused() // pauses
    assertEquals(4, vm.lastPlayFeedbackCount.value)
    vm.toggleMeditationPaused() // resumes
    assertEquals(5, vm.lastPlayFeedbackCount.value)
    vm.setMeditationPlaying(false)
    assertEquals(5, vm.lastPlayFeedbackCount.value)
  }

  @Test
  fun bellyGyroIntegrator_andCalibration_extractsTroughPeakAndBreathCycles() {
    val integrator = BellyGyroIntegrator()
    // Simulate resting exhale trough around 0 deg, then rising inhale on tilted belly orientation (X+Y)
    val exhaleSamples = listOf(0.05f to -0.02f, -0.02f to 0.03f, 0.01f to 0.01f)
    val inhaleSamples = listOf(2.40f to 1.80f, 2.45f to 1.82f, 2.38f to 1.79f)
    val calib = calibrateBellyBaselineFromWindows(exhaleSamples, inhaleSamples)

    // Calibrated amplitude along diagonal (~hypot(2.4, 1.8) = 3.0 deg)
    assertEquals(3.0f, calib.calibratedAmplitudeDeg, 0.25f)
    assertTrue(calib.axisX > 0.7f && calib.axisY > 0.5f)

    // Simulate gyro motion feeding 2 clean ~6.0s breath cycles
    val tracker = BellyBreathCycleTracker()
    var ts = 1_000L
    val detected = mutableListOf<BellyBreathCycle>()
    integrator.reset()
    repeat(2) {
      // Inhale up ~3s
      repeat(15) {
        integrator.feedGyroSample(gxRadPerSec = 0.024f, gyRadPerSec = 0.018f, dtSec = 0.2f, leakTauSec = 0f)
        ts += 200L
        val disp = (integrator.angleXDeg * calib.axisX + integrator.angleYDeg * calib.axisY) - calib.exhaleTroughDeg
        tracker.feed(ts, disp, calib.calibratedAmplitudeDeg)?.let { detected.add(it) }
      }
      // Exhale down ~3s
      repeat(15) {
        integrator.feedGyroSample(gxRadPerSec = -0.024f, gyRadPerSec = -0.018f, dtSec = 0.2f, leakTauSec = 0f)
        ts += 200L
        val disp = (integrator.angleXDeg * calib.axisX + integrator.angleYDeg * calib.axisY) - calib.exhaleTroughDeg
        tracker.feed(ts, disp, calib.calibratedAmplitudeDeg)?.let { detected.add(it) }
      }
    }
    // Slight start of next inhale closes 2nd cycle trough
    repeat(8) {
      integrator.feedGyroSample(gxRadPerSec = 0.024f, gyRadPerSec = 0.018f, dtSec = 0.2f, leakTauSec = 0f)
      ts += 200L
      val disp = (integrator.angleXDeg * calib.axisX + integrator.angleYDeg * calib.axisY) - calib.exhaleTroughDeg
      tracker.feed(ts, disp, calib.calibratedAmplitudeDeg)?.let { detected.add(it) }
    }

    assertTrue("Expected at least 2 detected belly cycles, was ${detected.size}", detected.size >= 2)
    assertTrue("Measured amplitude should be significant", detected.first().amplitudeDeg >= 1.5f)
  }

  @Test
  fun bellyDriftEvaluation_detectsShallowBellyBreathingAndRhythmDriftWithCooldown() {
    val settings = BellyAlertSettings(
      amplitudeSensitivityPct = 50,
      rhythmTolerancePct = 25,
      reminderCooldownSec = 20
    )

    // Case 1: Deep amplitude (~3.0 deg) & matching 8.0s rhythm for Turtle -> healthy
    val goodCycles = listOf(
      BellyBreathCycle(0L, 4000L, 8000L, 0f, 3.0f, 3.0f, 8.0f),
      BellyBreathCycle(8000L, 12000L, 16000L, 0f, 2.9f, 2.9f, 8.0f)
    )
    val goodEval = evaluateBellyPracticeAlert(
      recentCycles = goodCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.0f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 16_000L,
      lastAlertAtMs = 0L,
      nowMs = 17_000L,
      settings = settings,
      guide = MeditationGuide.TURTLE
    )
    assertEquals(BellyAlertType.NONE, goodEval.alertType)
    assertFalse(goodEval.shouldEmitReminder)

    // Case 2: User switches to shallow chest breathing (belly amplitude drops to 0.8 deg < 50% of 3.0)
    val shallowCycles = listOf(
      BellyBreathCycle(20_000L, 24_000L, 28_000L, 0f, 0.8f, 0.8f, 8.0f),
      BellyBreathCycle(28_000L, 32_000L, 36_000L, 0f, 0.7f, 0.7f, 8.0f)
    )
    val shallowEval = evaluateBellyPracticeAlert(
      recentCycles = shallowCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.0f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 36_000L,
      lastAlertAtMs = 0L,
      nowMs = 37_000L,
      settings = settings,
      guide = MeditationGuide.OWL
    )
    assertEquals(BellyAlertType.SHALLOW_BELLY, shallowEval.alertType)
    assertTrue(shallowEval.shouldEmitReminder)

    // Case 3: Cooldown blocks duplicate alert inside 20s window
    val suppressedEval = evaluateBellyPracticeAlert(
      recentCycles = shallowCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.0f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 36_000L,
      lastAlertAtMs = 37_000L,
      nowMs = 45_000L,
      settings = settings,
      guide = MeditationGuide.OWL
    )
    assertEquals(BellyAlertType.SHALLOW_BELLY, suppressedEval.alertType)
    assertFalse(suppressedEval.shouldEmitReminder)

    // Case 4: Good amplitude (3.0 deg) but rhythm rushed to 4.0s vs target 8.8s (Bear/Chakra) -> rhythm drift
    val fastCycles = listOf(
      BellyBreathCycle(60_000L, 62_000L, 64_000L, 0f, 3.0f, 3.0f, 4.0f),
      BellyBreathCycle(64_000L, 66_000L, 68_000L, 0f, 3.1f, 3.1f, 4.0f)
    )
    val rhythmEval = evaluateBellyPracticeAlert(
      recentCycles = fastCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.8f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 68_000L,
      lastAlertAtMs = 37_000L,
      nowMs = 69_000L,
      settings = settings,
      guide = MeditationGuide.BEAR
    )
    assertEquals(BellyAlertType.RHYTHM_DRIFT, rhythmEval.alertType)
    assertTrue(rhythmEval.shouldEmitReminder)
  }

  @Test
  fun bellyHistory_accumulatesBestWorkingResultsAndReplacesNonWorkingWithNewData() {
    var history = emptyMap<BellyProfileKey, List<BellyPracticeRecord>>()
    val turtleLyingKey = BellyProfileKey(MeditationGuide.TURTLE, BellyPosture.LYING)
    val chakraLyingKey = BellyProfileKey(MeditationGuide.CHAKRA, BellyPosture.LYING)
    val owlLyingKey = BellyProfileKey(MeditationGuide.OWL, BellyPosture.LYING)

    // Seed 6 strong working results and 4 old non-working/weak attempts (total 10)
    for (i in 1..6) {
      history = appendBellyPracticeRecord(
        history,
        BellyPracticeRecord(
          id = "work_$i",
          guide = MeditationGuide.TURTLE,
          posture = BellyPosture.LYING,
          timestampMs = i * 10_000L,
          exhaleTroughDeg = 0f,
          inhalePeakDeg = 2.8f,
          calibratedAmplitudeDeg = 2.8f,
          workingAmplitudeDeg = 2.7f,
          targetCycleSec = 10.0f,
          measuredCycleSec = 9.8f,
          durationSec = 300,
          remindersTriggered = 0,
          qualityScore = 84 + i,
          cyclesCompleted = 20
        )
      )
    }
    for (i in 1..4) {
      history = appendBellyPracticeRecord(
        history,
        BellyPracticeRecord(
          id = "bad_$i",
          guide = MeditationGuide.TURTLE,
          posture = BellyPosture.LYING,
          timestampMs = 100_000L + i * 5_000L,
          exhaleTroughDeg = 0f,
          inhalePeakDeg = 2.5f,
          calibratedAmplitudeDeg = 2.5f,
          workingAmplitudeDeg = 0.2f,
          targetCycleSec = 10.0f,
          measuredCycleSec = 4.0f,
          durationSec = 6,
          remindersTriggered = 3,
          qualityScore = 30,
          cyclesCompleted = 0
        )
      )
    }
    history = appendBellyPracticeRecord(
      history,
      BellyPracticeRecord(
        id = "chakra_1",
        guide = MeditationGuide.CHAKRA,
        posture = BellyPosture.LYING,
        timestampMs = 500_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 2.4f,
        calibratedAmplitudeDeg = 2.4f,
        workingAmplitudeDeg = 2.3f,
        targetCycleSec = 6.8f,
        measuredCycleSec = 6.9f,
        durationSec = 600,
        remindersTriggered = 0,
        qualityScore = 96,
        cyclesCompleted = 40
      )
    )

    // Baseline ignores the 4 non-working runs and reflects exclusively the 6 working ones (~2.75 deg, ~9.8s)
    val initialBase = computeBellyIndividualBaseline(
      MeditationGuide.TURTLE,
      history[turtleLyingKey].orEmpty(),
      10.0f,
      BellyPosture.LYING
    )
    assertEquals(6, initialBase.workingCount)
    assertTrue("Baseline amplitude must not be pulled down by non-working 0.2f runs", initialBase.amplitudeDeg >= 2.5f)
    assertEquals(9.8f, initialBase.workingCycleSec, 0.1f)

    // New working run replaces oldest non-working attempt ("bad_1") instead of any "work_*" run
    history = appendBellyPracticeRecord(
      history,
      BellyPracticeRecord(
        id = "work_new",
        guide = MeditationGuide.TURTLE,
        posture = BellyPosture.LYING,
        timestampMs = 200_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 3.0f,
        calibratedAmplitudeDeg = 3.0f,
        workingAmplitudeDeg = 2.9f,
        targetCycleSec = 10.0f,
        measuredCycleSec = 10.0f,
        durationSec = 360,
        remindersTriggered = 0,
        qualityScore = 95,
        cyclesCompleted = 24
      )
    )
    val afterOneMoreWork = history[turtleLyingKey].orEmpty()
    assertEquals(MAX_BELLY_HISTORY_PER_GUIDE, afterOneMoreWork.size)
    assertTrue(afterOneMoreWork.none { it.id == "bad_1" })
    assertTrue(afterOneMoreWork.any { it.id == "work_new" })
    assertEquals(7, afterOneMoreWork.count { it.isWorkingResult })

    // Fill remaining 3 non-working slots with 3 more working results -> all 10 become working benchmarks
    for (k in 1..3) {
      history = appendBellyPracticeRecord(
        history,
        BellyPracticeRecord(
          id = "work_fill_$k",
          guide = MeditationGuide.TURTLE,
          posture = BellyPosture.LYING,
          timestampMs = 300_000L + k * 10_000L,
          exhaleTroughDeg = 0f,
          inhalePeakDeg = 2.9f,
          calibratedAmplitudeDeg = 2.9f,
          workingAmplitudeDeg = 2.8f,
          targetCycleSec = 10.0f,
          measuredCycleSec = 9.9f,
          durationSec = 300,
          remindersTriggered = 0,
          qualityScore = 91 + k,
          cyclesCompleted = 22
        )
      )
    }
    assertEquals(10, history[turtleLyingKey]!!.count { it.isWorkingResult })

    // Once all 10 slots hold strong working benchmarks, a weak/non-working run does NOT overwrite them
    history = appendBellyPracticeRecord(
      history,
      BellyPracticeRecord(
        id = "bad_late",
        guide = MeditationGuide.TURTLE,
        posture = BellyPosture.LYING,
        timestampMs = 900_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 2.5f,
        calibratedAmplitudeDeg = 2.5f,
        workingAmplitudeDeg = 0.1f,
        targetCycleSec = 10.0f,
        measuredCycleSec = 3.0f,
        durationSec = 5,
        remindersTriggered = 4,
        qualityScore = 25,
        cyclesCompleted = 0
      )
    )
    val protectedTen = history[turtleLyingKey].orEmpty()
    assertEquals(10, protectedTen.size)
    assertTrue(protectedTen.none { it.id == "bad_late" })
    assertEquals(10, protectedTen.count { it.isWorkingResult })

    // A stronger working result (quality 99) displaces the weakest of the 10 working benchmarks (work_1, quality 85)
    history = appendBellyPracticeRecord(
      history,
      BellyPracticeRecord(
        id = "work_best",
        guide = MeditationGuide.TURTLE,
        posture = BellyPosture.LYING,
        timestampMs = 950_000L,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 3.1f,
        calibratedAmplitudeDeg = 3.1f,
        workingAmplitudeDeg = 3.0f,
        targetCycleSec = 10.0f,
        measuredCycleSec = 10.0f,
        durationSec = 420,
        remindersTriggered = 0,
        qualityScore = 99,
        cyclesCompleted = 30
      )
    )
    val upgradedTen = history[turtleLyingKey].orEmpty()
    assertEquals(10, upgradedTen.size)
    assertTrue(upgradedTen.any { it.id == "work_best" })
    assertTrue(upgradedTen.none { it.id == "work_1" })

    assertEquals(1, history[chakraLyingKey].orEmpty().size)
    assertEquals(0, history[owlLyingKey].orEmpty().size)

    val owlBase = computeBellyIndividualBaseline(MeditationGuide.OWL, emptyList(), 8.8f, BellyPosture.LYING)
    assertFalse(owlBase.canSkipAutoCalibration)
  }

  @Test
  fun bellyPosture_sittingVsLying_separatesBaselinesThresholdsAndSupports3AxisGyro() {
    // 1. Sitting upright often rotates primarily around Z/diagonal with gentler excursion (~0.65 deg vs 2-3 deg lying)
    val exhale3D = listOf(Triple(0.01f, -0.01f, 0.0f), Triple(0.0f, 0.02f, 0.01f))
    val inhale3D = listOf(Triple(0.15f, 0.12f, 0.62f), Triple(0.16f, 0.10f, 0.64f))
    val sittingCalib = calibrateBellyBaseline3D(
      exhaleSamples = exhale3D,
      inhaleSamples = inhale3D,
      posture = BellyPosture.SITTING
    )
    assertTrue("Sitting Z axis should dominate 3D projection, was ${sittingCalib.axisZ}", sittingCalib.axisZ > 0.85f)
    assertEquals(0.65f, sittingCalib.calibratedAmplitudeDeg, 0.12f)

    // 2. Feed 3-axis gyro samples with small authentic sitting cycles (~0.55-0.65 deg) -> tracker detects cycles using sitting threshold
    val integrator = BellyGyroIntegrator()
    val tracker = BellyBreathCycleTracker()
    var ts = 1_000L
    val detected = mutableListOf<BellyBreathCycle>()
    repeat(2) {
      repeat(30) {
        integrator.feedGyroSample(gxRadPerSec = 0.0008f, gyRadPerSec = 0.0006f, dtSec = 0.1f, leakTauSec = 0f, gzRadPerSec = 0.0036f)
        ts += 100L
        val disp = (integrator.angleXDeg * sittingCalib.axisX +
          integrator.angleYDeg * sittingCalib.axisY +
          integrator.angleZDeg * sittingCalib.axisZ) - sittingCalib.exhaleTroughDeg
        tracker.feed(ts, disp, sittingCalib.calibratedAmplitudeDeg, BellyPosture.SITTING.minMotionDeg)?.let { detected.add(it) }
      }
      repeat(30) {
        integrator.feedGyroSample(gxRadPerSec = -0.0008f, gyRadPerSec = -0.0006f, dtSec = 0.1f, leakTauSec = 0f, gzRadPerSec = -0.0036f)
        ts += 100L
        val disp = (integrator.angleXDeg * sittingCalib.axisX +
          integrator.angleYDeg * sittingCalib.axisY +
          integrator.angleZDeg * sittingCalib.axisZ) - sittingCalib.exhaleTroughDeg
        tracker.feed(ts, disp, sittingCalib.calibratedAmplitudeDeg, BellyPosture.SITTING.minMotionDeg)?.let { detected.add(it) }
      }
    }
    repeat(16) {
      integrator.feedGyroSample(gxRadPerSec = 0.0008f, gyRadPerSec = 0.0006f, dtSec = 0.1f, leakTauSec = 0f, gzRadPerSec = 0.0036f)
      ts += 100L
      val disp = (integrator.angleXDeg * sittingCalib.axisX +
        integrator.angleYDeg * sittingCalib.axisY +
        integrator.angleZDeg * sittingCalib.axisZ) - sittingCalib.exhaleTroughDeg
      tracker.feed(ts, disp, sittingCalib.calibratedAmplitudeDeg, BellyPosture.SITTING.minMotionDeg)?.let { detected.add(it) }
    }
    assertTrue("Expected sitting tracker to detect at least 2 valid smaller-amplitude cycles, got ${detected.size}", detected.size >= 2)

    // 3. Evaluate alert in SITTING posture with 0.60 deg cycles against 0.65 deg baseline -> valid & NO false shallow alert
    val sittingEval = evaluateBellyPracticeAlert(
      recentCycles = detected.takeLast(2),
      calibratedAmplitudeDeg = sittingCalib.calibratedAmplitudeDeg,
      targetCycleSec = 6.0f,
      monitoringStartedAtMs = 1_000L,
      lastBreathActivityAtMs = ts,
      lastAlertAtMs = 0L,
      nowMs = ts + 500L,
      settings = BellyAlertSettings(amplitudeSensitivityPct = 50, rhythmTolerancePct = 25),
      guide = MeditationGuide.OWL,
      posture = BellyPosture.SITTING
    )
    assertEquals(BellyAlertType.NONE, sittingEval.alertType)
    assertFalse(sittingEval.shouldEmitReminder)

    // 4. Same 0.35 deg reading is valid for SITTING (>= 0.25f) when calibrated ~0.5f, yet invalid/too small for LYING (< 0.45f)
    assertTrue(
      computeIsBellyRecordWorking(
        calibratedAmplitudeDeg = 0.50f,
        workingAmplitudeDeg = 0.35f,
        durationSec = 60,
        qualityScore = 88,
        cyclesCompleted = 6,
        posture = BellyPosture.SITTING
      )
    )
    assertFalse(
      computeIsBellyRecordWorking(
        calibratedAmplitudeDeg = 0.50f,
        workingAmplitudeDeg = 0.35f,
        durationSec = 60,
        qualityScore = 88,
        cyclesCompleted = 6,
        posture = BellyPosture.LYING
      )
    )

    // 5. History stays cleanly separated between (OWL, SITTING) and (OWL, LYING)
    var history = emptyMap<BellyProfileKey, List<BellyPracticeRecord>>()
    history = appendBellyPracticeRecord(
      history,
      BellyPracticeRecord(
        id = "owl_sit",
        guide = MeditationGuide.OWL,
        posture = BellyPosture.SITTING,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 0.65f,
        calibratedAmplitudeDeg = 0.65f,
        workingAmplitudeDeg = 0.60f,
        targetCycleSec = 6.0f,
        measuredCycleSec = 6.1f,
        durationSec = 120,
        remindersTriggered = 0,
        qualityScore = 92,
        cyclesCompleted = 12
      )
    )
    history = appendBellyPracticeRecord(
      history,
      BellyPracticeRecord(
        id = "owl_lie",
        guide = MeditationGuide.OWL,
        posture = BellyPosture.LYING,
        exhaleTroughDeg = 0f,
        inhalePeakDeg = 2.9f,
        calibratedAmplitudeDeg = 2.9f,
        workingAmplitudeDeg = 2.8f,
        targetCycleSec = 8.8f,
        measuredCycleSec = 8.7f,
        durationSec = 180,
        remindersTriggered = 0,
        qualityScore = 94,
        cyclesCompleted = 14
      )
    )

    val sitBase = computeBellyIndividualBaseline(
      MeditationGuide.OWL,
      history[BellyProfileKey(MeditationGuide.OWL, BellyPosture.SITTING)].orEmpty(),
      8.8f,
      BellyPosture.SITTING
    )
    val lieBase = computeBellyIndividualBaseline(
      MeditationGuide.OWL,
      history[BellyProfileKey(MeditationGuide.OWL, BellyPosture.LYING)].orEmpty(),
      8.8f,
      BellyPosture.LYING
    )
    assertEquals(1, sitBase.workingCount)
    assertEquals(1, lieBase.workingCount)
    assertTrue("Sitting baseline (~0.63 deg) and lying baseline (~2.85 deg) must remain separate", lieBase.amplitudeDeg > sitBase.amplitudeDeg * 3f)
  }

  @Test
  fun bellyFullscreenBounds_clampsMinMaxCorridorAndFormatsViewportRange() {
    // Adjusting Min above (Max - minSpan) must clamp safely to preserve minimum corridor width
    val clampedMin = adjustBellyMinBound(currentMaxDeg = 1.2f, candidateMinDeg = 1.15f, minSpanDeg = 0.25f)
    assertEquals(0.95f, clampedMin, 0.001f)

    // Adjusting Max below (Min + minSpan) must clamp upward safely
    val clampedMax = adjustBellyMaxBound(currentMinDeg = 0.5f, candidateMaxDeg = 0.4f, minSpanDeg = 0.25f)
    assertEquals(0.75f, clampedMax, 0.001f)

    // Viewport range adapts cleanly to include both user boundaries and any temporary live overshoot
    val (vMin, vMax) = computeBellyVisualizerRange(
      waveSamples = listOf(-0.2f, 0.5f, 2.8f),
      liveDeg = 2.9f,
      minBoundDeg = 0.0f,
      maxBoundDeg = 2.0f,
      minSpanDeg = 0.25f
    )
    assertTrue("Viewport min should sit comfortably below -0.2f", vMin < -0.2f)
    assertTrue("Viewport max should sit comfortably above 2.9f", vMax > 2.9f)

    // Corridor fraction maps position between adjusted Min and Max cleanly
    assertEquals(0f, computeBellyCorridorFraction(liveDeg = 0.2f, minBoundDeg = 0.2f, maxBoundDeg = 2.2f), 0.001f)
    assertEquals(0.5f, computeBellyCorridorFraction(liveDeg = 1.2f, minBoundDeg = 0.2f, maxBoundDeg = 2.2f), 0.001f)
    assertEquals(1.0f, computeBellyCorridorFraction(liveDeg = 2.2f, minBoundDeg = 0.2f, maxBoundDeg = 2.2f), 0.001f)

    // Movable Zero (0 deg) line clamps safely and stays visible inside viewport range
    assertEquals(-25.0f, adjustBellyZeroLine(-40.0f), 0.001f)
    assertEquals(35.0f, adjustBellyZeroLine(50.0f), 0.001f)
    assertEquals(0.75f, adjustBellyZeroLine(0.75f), 0.001f)
    val (zMin, zMax) = computeBellyVisualizerRange(
      waveSamples = listOf(0.5f, 1.5f),
      liveDeg = 1.0f,
      minBoundDeg = 0.5f,
      maxBoundDeg = 2.0f,
      minSpanDeg = 0.25f,
      zeroLineDeg = -2.5f
    )
    assertTrue("Viewport min must stay below shifted zeroLineDeg (-2.5f)", zMin < -2.5f)
    assertTrue("Viewport max must stay above maxBoundDeg (2.0f)", zMax > 2.0f)
  }

  @Test
  fun bellyOrientationAndPlayPause_tracksHorizontalAxisAndPreservesTimersOnPause() {
    // 1. Tiny-motion fallback respects HORIZONTAL (Y-axis) vs VERTICAL (X-axis)
    val tinyExhale = listOf(Triple(0f, 0f, 0f))
    val tinyInhale = listOf(Triple(0.01f, 0.02f, 0f))
    val horizFallback = calibrateBellyBaseline3D(
      exhaleSamples = tinyExhale,
      inhaleSamples = tinyInhale,
      posture = BellyPosture.LYING,
      fallbackOrientation = BellyPhoneOrientation.HORIZONTAL
    )
    assertEquals(0f, horizFallback.axisX, 0.001f)
    assertEquals(1f, horizFallback.axisY, 0.001f)

    val vertFallback = calibrateBellyBaseline3D(
      exhaleSamples = tinyExhale,
      inhaleSamples = tinyInhale,
      posture = BellyPosture.LYING,
      fallbackOrientation = BellyPhoneOrientation.VERTICAL
    )
    assertEquals(1f, vertFallback.axisX, 0.001f)
    assertEquals(0f, vertFallback.axisY, 0.001f)

    // 2. Real horizontal placement rotates primarily around Y axis during breathing
    val horizCalib = calibrateBellyBaseline3D(
      exhaleSamples = listOf(Triple(0.02f, 0.0f, 0.0f)),
      inhaleSamples = listOf(Triple(0.15f, 2.3f, 0.05f)),
      posture = BellyPosture.LYING,
      fallbackOrientation = BellyPhoneOrientation.HORIZONTAL
    )
    assertTrue("Expected horizontal Y axis dominance, got ${horizCalib.axisY}", horizCalib.axisY > 0.95f)
    assertEquals(2.3f, horizCalib.calibratedAmplitudeDeg, 0.1f)

    // 3. Prep prompts describe horizontal vs vertical placement explicitly
    val (vertPrompt, _) = buildBellyPrepPrompt(BellyPosture.LYING, BellyPhoneOrientation.VERTICAL)
    val (horizPrompt, _) = buildBellyPrepPrompt(BellyPosture.LYING, BellyPhoneOrientation.HORIZONTAL)
    assertTrue(vertPrompt.contains("вертикально", ignoreCase = true))
    assertTrue(horizPrompt.contains("горизонтально", ignoreCase = true))

    // 4. Pausing for 40 seconds and resuming must shift monitoring timestamps so no false stagnation fires
    val pausedMs = 40_000L
    val startMs = 10_000L
    val lastBreathMs = 15_000L
    val lastAlertMs = 12_000L
    val shifted = shiftBellyMonitoringTimestampsForPause(
      pausedDeltaMs = pausedMs,
      monitoringStartedAtMs = startMs,
      lastBreathActivityAtMs = lastBreathMs,
      lastAlertAtMs = lastAlertMs
    )
    val resumeNowMs = 58_000L // Only 3s of active elapsed time since last breath after subtracting 40s pause
    val postResumeEval = evaluateBellyPracticeAlert(
      recentCycles = emptyList(),
      calibratedAmplitudeDeg = 2.0f,
      targetCycleSec = 8.0f,
      monitoringStartedAtMs = shifted.monitoringStartedAtMs,
      lastBreathActivityAtMs = shifted.lastBreathActivityAtMs,
      lastAlertAtMs = shifted.lastAlertAtMs,
      nowMs = resumeNowMs,
      settings = BellyAlertSettings(),
      guide = MeditationGuide.OWL,
      posture = BellyPosture.LYING
    )
    assertEquals(BellyAlertType.NONE, postResumeEval.alertType)
    assertFalse(postResumeEval.shouldEmitReminder)
  }

  @Test
  fun bellyAutoAxisTracker_detectsVerticalHorizontalAndDiagonalHighestAmplitude() {
    val tracker = BellyAutoAxisTracker(maxSamples = 40, minSampleIntervalMs = 40L)
    var ts = 1_000L

    // 1. Vertical placement: X oscillates +-1.5 deg (3.0 deg peak-to-peak), Y tiny 0.1 deg tremor
    repeat(30) { i ->
      val phase = kotlin.math.sin(i * 0.35).toFloat()
      tracker.feed(ts, angleXDeg = phase * 1.5f, angleYDeg = phase * 0.08f, angleZDeg = 0f)
      ts += 50L
    }
    val vertRes = tracker.currentResult()
    assertTrue(vertRes.isConfident)
    assertEquals(BellyPhoneOrientation.VERTICAL, vertRes.detectedPlacement)
    assertTrue("Expected vertical angle <= 20 deg, got ${vertRes.tiltAngleDeg}", vertRes.tiltAngleDeg <= 20)
    assertTrue("Expected X axis dominant, got ${vertRes.axisX}", kotlin.math.abs(vertRes.axisX) > 0.90f)

    // 2. Phone rotated diagonally ("наискосок" ~45 deg): equal X and Y oscillation (~2.8 deg peak-to-peak along diagonal)
    tracker.reset(BellyPhoneOrientation.AUTO)
    repeat(32) { i ->
      val phase = kotlin.math.sin(i * 0.35).toFloat()
      tracker.feed(ts, angleXDeg = phase * 1.0f, angleYDeg = phase * 1.0f, angleZDeg = 0.05f)
      ts += 50L
    }
    val diagRes = tracker.currentResult()
    assertTrue(diagRes.isConfident)
    assertEquals(BellyPhoneOrientation.DIAGONAL, diagRes.detectedPlacement)
    assertTrue("Expected diagonal angle ~45 deg (21..69), got ${diagRes.tiltAngleDeg}", diagRes.tiltAngleDeg in 35..55)
    assertTrue("Expected combined diagonal span ~2.8 deg, got ${diagRes.peakToPeakAmpDeg}", diagRes.peakToPeakAmpDeg > 2.4f)

    // 3. Mid-session transition from diagonal/vertical to horizontal (Y amplitude clearly dominates):
    // Rolling window drops old diagonal samples and seamlessly aligns to Y axis
    repeat(45) { i ->
      val phase = kotlin.math.sin(i * 0.35).toFloat()
      tracker.feed(ts, angleXDeg = phase * 0.05f, angleYDeg = phase * 1.4f, angleZDeg = 0f)
      ts += 50L
    }
    val horizRes = tracker.currentResult()
    assertEquals(BellyPhoneOrientation.HORIZONTAL, horizRes.detectedPlacement)
    assertTrue("Expected horizontal angle >= 70 deg, got ${horizRes.tiltAngleDeg}", horizRes.tiltAngleDeg >= 70)
    assertTrue("Expected Y axis dominant after phone turn, got ${horizRes.axisY}", kotlin.math.abs(horizRes.axisY) > 0.90f)
  }

  @Test
  fun bellyTimeWindowAndReversals_slicesByTimeAndFindsTurnaroundLimits() {
    // 1. Time window step adjustment clamps strictly in [5..120] seconds
    assertEquals(21, adjustBellyTimeWindowSec(20, +1))
    assertEquals(19, adjustBellyTimeWindowSec(20, -1))
    assertEquals(5, adjustBellyTimeWindowSec(5, -1))
    assertEquals(120, adjustBellyTimeWindowSec(120, +1))

    // 2. Build 3 smooth breathing cycles across ~24 seconds (period 8s, trough ~0.1 deg, peak ~1.9 deg)
    val samples = ArrayList<BellyWaveSample>()
    var ts = 10_000L
    for (i in 0..240) {
      val tSec = i * 0.1f
      val wave = 1.0f - 0.9f * kotlin.math.cos((2.0 * kotlin.math.PI * tSec) / 8.0).toFloat()
      samples.add(BellyWaveSample(timestampMs = ts, deg = wave))
      ts += 100L
    }

    val last8s = sliceBellyWaveWindow(samples, windowSec = 8)
    val last24s = sliceBellyWaveWindow(samples, windowSec = 24)
    assertTrue("24s window should retain much more history than 8s window", last24s.size > last8s.size * 2)

    // 3. Reversal extraction finds upper inhale peaks (~1.9 deg) and lower exhale troughs (~0.1 deg)
    val summary = extractBellyReversals(last24s, minMotionDeg = 0.45f, expectedSpanDeg = 1.8f)
    val peaks = summary.points.filter { it.kind == BellyReversalKind.INHALE_PEAK }
    val troughs = summary.points.filter { it.kind == BellyReversalKind.EXHALE_TROUGH }
    assertTrue("Expected >= 2 inhale turnaround markers in 24s, got ${peaks.size}", peaks.size >= 2)
    assertTrue("Expected >= 2 exhale turnaround markers in 24s, got ${troughs.size}", troughs.size >= 2)
    assertEquals(1.9f, summary.upperExcursionDeg ?: -1f, 0.15f)
    assertEquals(0.1f, summary.lowerExcursionDeg ?: -1f, 0.15f)

    // 4. Auto-fit wave range scales strictly around the actual waveform + turnaround bands (no inflated fixed bounds)
    val (autoMin, autoMax) = computeBellyAutoWaveRange(
      waveSamples = last24s.map { it.deg },
      liveDeg = 1.0f,
      upperExcursionDeg = summary.upperExcursionDeg,
      lowerExcursionDeg = summary.lowerExcursionDeg,
      minSpanDeg = 0.55f
    )
    assertTrue("Auto min ($autoMin) should sit tightly below 0.1f", autoMin < 0.1f && autoMin > -1.0f)
    assertTrue("Auto max ($autoMax) should sit tightly above 1.9f", autoMax > 1.9f && autoMax < 3.0f)
  }

  @Test
  fun bellyHeartRateTracker_detectsPeriodicCardiacBeatsAndRejectsShortOrFlatSignals() {
    val hrTracker = BellyHeartRateTracker()

    // 1. Less than 5 seconds of data -> insufficient
    var ts = 10_000L
    repeat(120) { i -> // 120 * 20ms = 2.4s
      val t = i * 0.02f
      val beatPhase = (t * (66f / 60f)) % 1f
      val impulse = if (beatPhase < 0.08f) 0.015f * kotlin.math.sin(beatPhase / 0.08f * kotlin.math.PI).toFloat() else 0f
      hrTracker.feed(ts, gxRadPerSec = impulse, gyRadPerSec = impulse * 0.4f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val tooShort = hrTracker.estimate()
    assertFalse(tooShort.hasEnoughData)
    assertNull(tooShort.bpm)

    // 2. Flat zero signal over 8 seconds -> insufficient / no false heart rate
    hrTracker.reset()
    repeat(400) {
      hrTracker.feed(ts, gxRadPerSec = 0f, gyRadPerSec = 0f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val flatRes = hrTracker.estimate()
    assertFalse(flatRes.hasEnoughData)
    assertNull(flatRes.bpm)

    // 3. Steady 66 BPM cardiac GCG micro-impulses layered on top of slow 0.12 Hz belly breathing (8 seconds)
    hrTracker.reset()
    val heartHz66 = 66f / 60f
    repeat(420) { i -> // 8.4s at 50 Hz
      val t = i * 0.02f
      val slowBreathGx = 0.025f * kotlin.math.sin(2.0 * kotlin.math.PI * 0.12 * t).toFloat()
      val phase = (t * heartHz66) % 1f
      // Crisp systolic micro-wavelet (~75ms) at each beat
      val gcg = if (phase < 0.08f) 0.018f * kotlin.math.sin(phase / 0.08f * kotlin.math.PI).toFloat() else 0f
      hrTracker.feed(ts, gxRadPerSec = slowBreathGx + gcg, gyRadPerSec = gcg * 0.5f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val est66 = hrTracker.estimate()
    assertTrue("Expected enough data for 66 BPM GCG signal", est66.hasEnoughData)
    assertNotNull(est66.bpm)
    assertTrue("Expected ~66 BPM (63..69), got ${est66.bpm}", est66.bpm!! in 63..69)

    // 4. Faster 108 BPM cardiac signal -> verifies shortest fundamental peak selection (does not lock on half-rate ~54 BPM)
    hrTracker.reset()
    val heartHz108 = 108f / 60f
    repeat(420) { i ->
      val t = i * 0.02f
      val phase = (t * heartHz108) % 1f
      val gcg = if (phase < 0.07f) 0.016f * kotlin.math.sin(phase / 0.07f * kotlin.math.PI).toFloat() else 0f
      hrTracker.feed(ts, gxRadPerSec = gcg, gyRadPerSec = gcg * 0.3f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val est108 = hrTracker.estimate()
    assertTrue("Expected enough data for 108 BPM signal", est108.hasEnoughData)
    assertNotNull(est108.bpm)
    assertTrue("Expected ~108 BPM (103..113), got ${est108.bpm}", est108.bpm!! in 103..113)
  }

  @Test
  fun bellyPhaseTimingAndKeepScreenOn_extractsInhaleExhaleStatusAndScreenAwakeFlag() {
    // 1. Target inhale/exhale helper maps each guide cleanly
    val (owlIn, owlEx) = computeBellyTargetPhaseSecs(MeditationGuide.OWL, 1.8f, 7.0f, 7.0f, 1.8f, 5.0f, 1.6f, 0.2f, 5.0f, 6.0f)
    assertEquals(1.8f, owlIn, 0.01f)
    assertEquals(7.0f, owlEx, 0.01f)

    // 2. Collecting status when no reversal pair exists yet
    val emptyTiming = extractBellyPhaseTiming(emptyList(), targetInhaleSec = 5.0f, targetExhaleSec = 5.0f)
    assertEquals(BellyPaceStatus.COLLECTING, emptyTiming.paceStatus)
    assertNull(emptyTiming.lastInhaleSec)
    assertNull(emptyTiming.lastExhaleSec)

    // 3. On-pace inhale (~4.9s) and exhale (~5.1s) vs 5.0s / 5.0s target -> ON_PACE ("В норме")
    val normPoints = listOf(
      BellyReversalPoint(1_000L, 0.0f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(5_900L, 2.0f, BellyReversalKind.INHALE_PEAK),
      BellyReversalPoint(11_000L, 0.0f, BellyReversalKind.EXHALE_TROUGH)
    )
    val normTiming = extractBellyPhaseTiming(normPoints, targetInhaleSec = 5.0f, targetExhaleSec = 5.0f, rhythmTolerancePct = 25)
    assertEquals(4.9f, normTiming.lastInhaleSec ?: -1f, 0.05f)
    assertEquals(5.1f, normTiming.lastExhaleSec ?: -1f, 0.05f)
    assertEquals(BellyPaceStatus.ON_PACE, normTiming.paceStatus)
    assertEquals("В норме", normTiming.paceLabel)

    // 4. Rushing (~2.0s inhale + ~2.4s exhale = 4.4s vs 10.0s target) -> TOO_FAST ("Торопитесь • замедлитесь")
    val fastPoints = listOf(
      BellyReversalPoint(1_000L, 0.0f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(3_000L, 1.8f, BellyReversalKind.INHALE_PEAK),
      BellyReversalPoint(5_400L, 0.0f, BellyReversalKind.EXHALE_TROUGH)
    )
    val fastTiming = extractBellyPhaseTiming(fastPoints, targetInhaleSec = 5.0f, targetExhaleSec = 5.0f, rhythmTolerancePct = 25)
    assertEquals(2.0f, fastTiming.lastInhaleSec ?: -1f, 0.05f)
    assertEquals(2.4f, fastTiming.lastExhaleSec ?: -1f, 0.05f)
    assertEquals(BellyPaceStatus.TOO_FAST, fastTiming.paceStatus)
    assertTrue(fastTiming.paceLabel.contains("Медленнее", ignoreCase = true))

    // 5. Screen-awake flag strictly active during running practice/calibration and off when IDLE or paused
    assertFalse(isBellyKeepScreenOnActive(BellyCalibrationStage.IDLE, isPaused = false))
    assertTrue(isBellyKeepScreenOnActive(BellyCalibrationStage.PREP_PLACE_PHONE, isPaused = false))
    assertTrue(isBellyKeepScreenOnActive(BellyCalibrationStage.MONITORING, isPaused = false))
    assertFalse(isBellyKeepScreenOnActive(BellyCalibrationStage.MONITORING, isPaused = true))
  }

  @Test
  fun bellyExpectedTrajectory_modelsGuideAsymmetryAndStaysContinuous() {
    // 1. OWL asymmetry (1.8s fast inhale, 7.0s slow exhale): peaks near 1.8s and returns to 0 at 8.8s
    assertEquals(0f, evaluateBellyExpectedFraction(0f, MeditationGuide.OWL, 1.8f, 7.0f), 0.001f)
    assertEquals(1f, evaluateBellyExpectedFraction(1.8f, MeditationGuide.OWL, 1.8f, 7.0f), 0.001f)
    val owlMidExhale = evaluateBellyExpectedFraction(5.3f, MeditationGuide.OWL, 1.8f, 7.0f)
    assertEquals(0.5f, owlMidExhale, 0.02f)
    assertEquals(0f, evaluateBellyExpectedFraction(8.799f, MeditationGuide.OWL, 1.8f, 7.0f), 0.01f)

    // 2. BEAR asymmetry (7.0s slow inhale, 1.8s fast exhale): rises steadily to 7.0s
    val bearEarly = evaluateBellyExpectedFraction(1.8f, MeditationGuide.BEAR, 7.0f, 1.8f)
    assertTrue("Bear at 1.8s should still be in lower half of inhale, got $bearEarly", bearEarly < 0.35f)
    assertEquals(1f, evaluateBellyExpectedFraction(7.0f, MeditationGuide.BEAR, 7.0f, 1.8f), 0.001f)

    // 3. CHAKRA double-inhale recoil: reaches first peak, dips slightly in micro-pause, then completes to 1.0
    val chakraIn = 1.6f + 0.2f + 5.0f
    val cEndP1 = evaluateBellyExpectedFraction(1.6f, MeditationGuide.CHAKRA, chakraIn, 1.8f, 1.6f, 0.2f, 5.0f)
    val cEndPause = evaluateBellyExpectedFraction(1.8f, MeditationGuide.CHAKRA, chakraIn, 1.8f, 1.6f, 0.2f, 5.0f)
    val cPeak = evaluateBellyExpectedFraction(chakraIn, MeditationGuide.CHAKRA, chakraIn, 1.8f, 1.6f, 0.2f, 5.0f)
    assertTrue("CHAKRA micro-pause must contract slightly below first inhale step", cEndPause < cEndP1)
    assertEquals(1f, cPeak, 0.01f)

    // 4. Phase anchor locks to first EXHALE_TROUGH when present, otherwise monitoring start
    val reversals = listOf(
      BellyReversalPoint(14_200L, 0.2f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(16_000L, 2.0f, BellyReversalKind.INHALE_PEAK)
    )
    assertEquals(14_200L, selectBellyExpectedPhaseAnchorMs(reversals, 10_000L, 0L))
    assertEquals(10_000L, selectBellyExpectedPhaseAnchorMs(emptyList(), 10_000L, 0L))

    // 5. Trajectory stays monotonically timed and strictly bounded inside [lowDeg..highDeg]
    val points = buildBellyExpectedTrajectory(
      startTsMs = 10_000L,
      endTsMs = 30_000L,
      anchorTsMs = 14_200L,
      lowDeg = 0.2f,
      highDeg = 2.0f,
      guide = MeditationGuide.OWL,
      targetInhaleSec = 1.8f,
      targetExhaleSec = 7.0f,
      sampleCount = 60
    )
    assertEquals(60, points.size)
    assertEquals(10_000L, points.first().timestampMs)
    assertEquals(30_000L, points.last().timestampMs)
    assertTrue(points.all { it.deg in 0.2f..2.0f })
  }

  @Test
  fun reminderMelodies_provideDistinctAcousticProfiles() {
    val presets = ReminderMelody.values().filter { it != ReminderMelody.CUSTOM_MELODY }
    assertTrue("Expected at least 10 distinct built-in melodies, got ${presets.size}", presets.size >= 10)
    assertTrue(presets.all { it.notesHz.isNotEmpty() && it.noteStepSec in 0.18..1.5 })

    // Distinct acoustic profiles (rhythmic patterns, steps, or rests)
    assertTrue(ReminderMelody.SOLAR_TRIPLE.notesHz.any { it == 0.0 })
    assertTrue(ReminderMelody.ZEN_DOUBLE_TAP.noteStepSec < ReminderMelody.TIBETAN_FLOW.noteStepSec)

    // Default behavior config uses SEQUENTIAL (one at a time + pause delay)
    assertEquals(ReminderCollisionMode.SEQUENTIAL, ReminderBehaviorConfig().collisionMode)
  }

  @Test
  fun meditationGyroGraph_chakraMirrorModeAndPerGuidePrefKeysWork() {
    // 1. Per-guide graph toggle SharedPreferences keys are distinct for all 5 guides
    val keys = MeditationGuide.values().map { meditationGraphPrefKey(it) }
    assertEquals(5, keys.size)
    assertEquals(5, keys.toSet().size)
    assertTrue(keys.contains("meditation_graph_enabled_owl"))
    assertTrue(keys.contains("meditation_graph_enabled_bear"))
    assertTrue(keys.contains("meditation_graph_enabled_turtle"))
    assertTrue(keys.contains("meditation_graph_enabled_chakra"))
    assertTrue(keys.contains("meditation_graph_enabled_inner_gaze"))

    // 2. Mirrored CHAKRA mode (1 slow inhale -> double-stage exhale: exhale1, microPause, exhale2)
    val longIn = 6.0f
    val p1 = 1.6f
    val mp = 0.2f
    val p2 = 5.0f
    val totalEx = p1 + mp + p2

    assertEquals(0f, evaluateBellyExpectedFraction(0f, MeditationGuide.CHAKRA, longIn, totalEx, p1, mp, p2, chakraMirrorMode = true), 0.001f)
    val midLongIn = evaluateBellyExpectedFraction(3.0f, MeditationGuide.CHAKRA, longIn, totalEx, p1, mp, p2, chakraMirrorMode = true)
    assertEquals(0.5f, midLongIn, 0.02f)
    assertEquals(1f, evaluateBellyExpectedFraction(longIn, MeditationGuide.CHAKRA, longIn, totalEx, p1, mp, p2, chakraMirrorMode = true), 0.01f)

    // First exhale lowers fraction; micro-pause slightly rebounds; second exhale settles to 0
    val endEx1 = evaluateBellyExpectedFraction(longIn + p1, MeditationGuide.CHAKRA, longIn, totalEx, p1, mp, p2, chakraMirrorMode = true)
    val endPause = evaluateBellyExpectedFraction(longIn + p1 + mp, MeditationGuide.CHAKRA, longIn, totalEx, p1, mp, p2, chakraMirrorMode = true)
    val endCycle = evaluateBellyExpectedFraction(longIn + totalEx - 0.001f, MeditationGuide.CHAKRA, longIn, totalEx, p1, mp, p2, chakraMirrorMode = true)
    assertTrue("Mirror CHAKRA exhale 1 should drop below peak, got $endEx1", endEx1 < 0.9f)
    assertTrue("Mirror CHAKRA micro-pause should rebound slightly from exhale 1, got $endPause vs $endEx1", endPause > endEx1)
    assertTrue("Mirror CHAKRA cycle end must approach 0, got $endCycle", endCycle < 0.02f)
  }

  @Test
  fun stopwatchStrictPulseDetection_rejectsBedsideNoiseAndClearsOnRemoval() {
    val tracker = BellyHeartRateTracker()
    val gate = StopwatchPulseGate()
    var ts = 20_000L

    // 1. Phone lying stationary on a bed with low-level MEMS thermal noise (±0.0007 rad/s) over 8s
    val rng = java.util.Random(42L)
    repeat(400) {
      val nx = (rng.nextGaussian() * 0.0004).toFloat()
      val ny = (rng.nextGaussian() * 0.0004).toFloat()
      val nz = (rng.nextGaussian() * 0.0004).toFloat()
      tracker.feed(ts, gxRadPerSec = nx, gyRadPerSec = ny, gzRadPerSec = nz, dtSec = 0.02f)
      ts += 20L
    }
    val bedNoiseEst = tracker.estimateStrictPulse(ts)
    assertFalse("Stationary bedside noise must be rejected", bedNoiseEst.hasEnoughData)
    assertNull(bedNoiseEst.bpm)
    assertNull(gate.update(bedNoiseEst))

    // 2. Active handling / non-periodic shaking jolts -> must be rejected
    tracker.reset()
    gate.reset()
    repeat(380) { i ->
      val jolt = if (i % 13 == 0 || i % 7 == 0) 0.22f else (rng.nextGaussian() * 0.02).toFloat()
      tracker.feed(ts, gxRadPerSec = jolt, gyRadPerSec = -jolt * 0.6f, gzRadPerSec = 0.05f, dtSec = 0.02f)
      ts += 20L
    }
    val joltEst = tracker.estimateStrictPulse(ts)
    assertFalse("Rough handling jolts must be rejected", joltEst.hasEnoughData)
    assertNull(joltEst.bpm)

    // 3. Real 72 BPM pulse when phone lies on chest/abdomen (7.5s) -> requires 2 consecutive gate hits
    tracker.reset()
    gate.reset()
    val hrHz = 72f / 60f
    repeat(380) { i ->
      val t = i * 0.02f
      val slowBreath = 0.018f * kotlin.math.sin(2.0 * kotlin.math.PI * 0.14 * t).toFloat()
      val phase = (t * hrHz) % 1f
      val gcg = if (phase < 0.075f) 0.014f * kotlin.math.sin(phase / 0.075f * kotlin.math.PI).toFloat() else 0f
      tracker.feed(ts, gxRadPerSec = slowBreath + gcg, gyRadPerSec = gcg * 0.45f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val pulseEst1 = tracker.estimateStrictPulse(ts)
    assertTrue("Real 72 BPM signal should pass strict check", pulseEst1.hasEnoughData)
    assertTrue("Expected ~72 BPM (68..76), got ${pulseEst1.bpm}", pulseEst1.bpm!! in 68..76)
    // First hit primes gate; second hit displays BPM
    assertNull(gate.update(pulseEst1))
    // Feed 320ms more real beats
    repeat(16) { i ->
      val t = (380 + i) * 0.02f
      val phase = (t * hrHz) % 1f
      val gcg = if (phase < 0.075f) 0.014f * kotlin.math.sin(phase / 0.075f * kotlin.math.PI).toFloat() else 0f
      tracker.feed(ts, gxRadPerSec = gcg, gyRadPerSec = gcg * 0.45f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val pulseEst2 = tracker.estimateStrictPulse(ts)
    val confirmed = gate.update(pulseEst2)
    assertNotNull("Expected confirmed BPM after 2 consecutive verified checks", confirmed)
    assertTrue("Expected ~72 BPM (68..76), got $confirmed", confirmed!! in 68..76)

    // 4. Stale stream (>2s without sensor events) clears after 2 misses
    val staleEst = tracker.estimateStrictPulse(ts + 2500L)
    assertFalse(staleEst.hasEnoughData)
    gate.update(staleEst) // miss 1
    assertNull("Stale stream must hide BPM cleanly", gate.update(staleEst)) // miss 2

    // 5. Moving phone from body onto bed (2.8s of low-noise flat bedside samples) -> recent window clears BPM
    repeat(140) {
      val nx = (rng.nextGaussian() * 0.0003).toFloat()
      tracker.feed(ts, gxRadPerSec = nx, gyRadPerSec = 0f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    val movedToBedEst = tracker.estimateStrictPulse(ts)
    assertFalse("Moving phone to bed should stop pulse detection via recent 2.5s window", movedToBedEst.hasEnoughData)
    assertNull(movedToBedEst.bpm)
  }

  @Test
  fun bellyAxisPolarity_autoDetectsInvertedAsymmetryAndFlipsWaveCleanly() {
    // 1. CHAKRA / FALCON inverted: slow rise (~3.9s) and fast fall (~2.4s), while target is 1.8s inhale / 7.0s exhale -> true
    val invertedChakraReversals = listOf(
      BellyReversalPoint(0L, 1.8f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(3900L, 3.8f, BellyReversalKind.INHALE_PEAK),
      BellyReversalPoint(6300L, 1.8f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(10200L, 3.8f, BellyReversalKind.INHALE_PEAK),
      BellyReversalPoint(12600L, 1.8f, BellyReversalKind.EXHALE_TROUGH)
    )
    assertTrue(
      "Inverted Chakra (slow rise 3.9s, fast fall 2.4s) should trigger auto-invert",
      shouldInvertBellyPolarityForAsymmetry(invertedChakraReversals, targetInhaleSec = 1.8f, targetExhaleSec = 7.0f)
    )

    // 2. Upright CHAKRA / FALCON (fast rise 1.8s, slow fall 7.0s) -> false
    val uprightChakraReversals = listOf(
      BellyReversalPoint(0L, 1.8f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(1800L, 3.8f, BellyReversalKind.INHALE_PEAK),
      BellyReversalPoint(8800L, 1.8f, BellyReversalKind.EXHALE_TROUGH),
      BellyReversalPoint(10600L, 3.8f, BellyReversalKind.INHALE_PEAK),
      BellyReversalPoint(17600L, 1.8f, BellyReversalKind.EXHALE_TROUGH)
    )
    assertFalse(
      "Aligned Chakra must NOT invert",
      shouldInvertBellyPolarityForAsymmetry(uprightChakraReversals, targetInhaleSec = 1.8f, targetExhaleSec = 7.0f)
    )

    // 3. BEAR inverted (target 6.0s slow inhale / 2.0s fast exhale, but wave falls slowly & rises fast) -> true
    assertTrue(
      "Inverted Bear (fast rise 1.8s, slow fall 7.0s for slow-in/fast-out target) should trigger auto-invert",
      shouldInvertBellyPolarityForAsymmetry(uprightChakraReversals, targetInhaleSec = 6.0f, targetExhaleSec = 2.0f)
    )
    assertFalse(
      "Aligned Bear must NOT invert",
      shouldInvertBellyPolarityForAsymmetry(invertedChakraReversals, targetInhaleSec = 6.0f, targetExhaleSec = 2.0f)
    )

    // 4. Symmetric TURTLE (5.0s / 5.0s) -> false
    assertFalse(
      "Symmetric Turtle must not auto-invert",
      shouldInvertBellyPolarityForAsymmetry(invertedChakraReversals, targetInhaleSec = 5.0f, targetExhaleSec = 5.0f)
    )

    // 5. Insufficient data (<2 cycles) -> false
    assertFalse(
      "Single cycle must not auto-invert prematurely",
      shouldInvertBellyPolarityForAsymmetry(invertedChakraReversals.take(3), targetInhaleSec = 1.8f, targetExhaleSec = 7.0f)
    )

    // 6. flipBellyWaveInPlace preserves vertical continuity & mirrors waveform in-place
    val rawAngle = 5.0f
    val origOrigin = 2.2f // unflipped projected = 5.0 - 2.2 = 2.8f
    val unflippedSamples = listOf(
      BellyWaveSample(1000L, 1.8f),
      BellyWaveSample(2000L, 3.8f),
      BellyWaveSample(3000L, 2.8f)
    )
    val flipped = flipBellyWaveInPlace(unflippedSamples, liveDeg = 2.8f, originDeg = origOrigin)
    assertEquals(3.8f, flipped.flippedSamples[0].deg, 0.001f)
    assertEquals(1.8f, flipped.flippedSamples[1].deg, 0.001f)
    assertEquals(2.8f, flipped.flippedSamples[2].deg, 0.001f)
    // Verify continuity with next negated sensor projection: rawAngle * (-1f) - newOrigin == flippedLiveDeg
    val nextProjected = (rawAngle * -1f) - flipped.newOriginDeg
    assertEquals(flipped.flippedLiveDeg, nextProjected, 0.001f)
    // When physical belly drops rawAngle 5.0 -> 3.0 (inverted gyro motion on inhale), flipped curve rises 2.8 -> 4.8!
    val inhaleProjected = (3.0f * -1f) - flipped.newOriginDeg
    assertTrue("After flip, decreasing raw angle on inhale must move graph UP (4.8 > 2.8)", inhaleProjected > nextProjected + 1.5f)

    // 7. BellyAutoAxisTracker.flipPolarity flips cur axis and preserves flipped sign on future samples
    val tracker = BellyAutoAxisTracker()
    var ts = 1000L
    repeat(30) { i ->
      val deg = 2.0f * kotlin.math.sin(i * 0.3f)
      tracker.feed(ts, angleXDeg = deg, angleYDeg = 0f, angleZDeg = 0f, minMotionDeg = 0.4f)
      ts += 60L
    }
    val beforeFlip = tracker.currentResult()
    assertTrue(beforeFlip.isConfident)
    tracker.flipPolarity()
    val rightAfterFlip = tracker.currentResult()
    assertEquals(-beforeFlip.axisX, rightAfterFlip.axisX, 0.01f)
    repeat(10) { i ->
      val deg = 2.0f * kotlin.math.sin((30 + i) * 0.3f)
      tracker.feed(ts, angleXDeg = deg, angleYDeg = 0f, angleZDeg = 0f, minMotionDeg = 0.4f)
      ts += 60L
    }
    val afterMoreSamples = tracker.currentResult()
    assertTrue("Flipped polarity must remain preserved across future PCA updates", kotlin.math.sign(afterMoreSamples.axisX) == kotlin.math.sign(rightAfterFlip.axisX))
  }

  @Test
  fun bellyAxisPolarity_guideAlignmentFixesTurtleAndRejectsHandJolts() {
    val originMs = 10_000L

    // 1. Symmetric TURTLE (5s/5s): inverted belly wave with 450ms human lag triggers auto-invert in ~8s
    val invertedTurtleSamples = ArrayList<BellyWaveSample>()
    for (step in 0..80) {
      val ts = originMs + 500L + step * 100L
      val frac = evaluateBellyExpectedFraction(
        elapsedSec = (ts - originMs - 450L) / 1000f,
        guide = MeditationGuide.TURTLE,
        targetInhaleSec = 5.0f,
        targetExhaleSec = 5.0f
      )
      invertedTurtleSamples.add(BellyWaveSample(ts, 2.0f - frac * 2.2f))
    }
    assertTrue(
      "Inverted symmetric Turtle must auto-invert against active guide",
      shouldInvertBellyPolarityAgainstGuide(
        samples = invertedTurtleSamples,
        phaseOriginMs = originMs,
        guide = MeditationGuide.TURTLE,
        targetInhaleSec = 5.0f,
        targetExhaleSec = 5.0f
      )
    )

    // 2. Upright symmetric TURTLE with 600ms lag must NOT invert
    val uprightTurtleSamples = ArrayList<BellyWaveSample>()
    for (step in 0..80) {
      val ts = originMs + 500L + step * 100L
      val frac = evaluateBellyExpectedFraction(
        elapsedSec = (ts - originMs - 600L) / 1000f,
        guide = MeditationGuide.TURTLE,
        targetInhaleSec = 5.0f,
        targetExhaleSec = 5.0f
      )
      uprightTurtleSamples.add(BellyWaveSample(ts, 0.2f + frac * 2.2f))
    }
    assertFalse(
      "Upright Turtle must NOT invert",
      shouldInvertBellyPolarityAgainstGuide(
        samples = uprightTurtleSamples,
        phaseOriginMs = originMs,
        guide = MeditationGuide.TURTLE,
        targetInhaleSec = 5.0f,
        targetExhaleSec = 5.0f
      )
    )

    // 3. Flatline noise or phone-drop jump must NOT trigger guide-based invert
    val jumpSamples = uprightTurtleSamples.mapIndexed { idx, s ->
      if (idx == 25) s.copy(deg = s.deg + 9.0f) else s
    }
    assertFalse(
      "Phone handling jump must suppress auto-invert",
      shouldInvertBellyPolarityAgainstGuide(
        samples = jumpSamples,
        phaseOriginMs = originMs,
        guide = MeditationGuide.TURTLE,
        targetInhaleSec = 5.0f,
        targetExhaleSec = 5.0f
      )
    )

    // 4. BellyAutoAxisTracker rejects 18 deg hand-placement jolt along Y and locks onto clean X breathing after
    val tracker = BellyAutoAxisTracker(maxSamples = 40, minSampleIntervalMs = 40L)
    var ts = 1_000L
    repeat(10) { i ->
      tracker.feed(ts, angleXDeg = 0f, angleYDeg = (i * 2.5f), angleZDeg = 0f)
      ts += 50L
    }
    // Single large drop jolt placing phone on belly (> 3.8 deg jump)
    tracker.feed(ts, angleXDeg = 0f, angleYDeg = 0f, angleZDeg = 0f)
    ts += 50L
    assertFalse("Placement jolt must clear axis lock until breathing settles", tracker.currentResult().isConfident)

    repeat(24) { i ->
      val phase = kotlin.math.sin(i * 0.35).toFloat()
      tracker.feed(ts, angleXDeg = phase * 1.6f, angleYDeg = phase * 0.05f, angleZDeg = 0f)
      ts += 50L
    }
    val settled = tracker.currentResult()
    assertTrue("After settling into clean breathing, tracker must lock confidently", settled.isConfident)
    assertEquals(BellyPhoneOrientation.VERTICAL, settled.detectedPlacement)
  }

  @Test
  fun bellyHeartRateTracker_emitsRealTimeBeatTimestampsForTruePulseOnly() {
    val hrTracker = BellyHeartRateTracker()
    var ts = 50_000L

    // 1. Stationary bedside noise must not trigger real-time beatCount impulses
    val rng = java.util.Random(7L)
    repeat(300) {
      val nx = (rng.nextGaussian() * 0.0004).toFloat()
      val ny = (rng.nextGaussian() * 0.0004).toFloat()
      hrTracker.feed(ts, gxRadPerSec = nx, gyRadPerSec = ny, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    assertEquals("Bedside thermal noise must yield 0 beats", 0L, hrTracker.beatCount)
    assertEquals(0L, hrTracker.lastBeatTimestampMs)

    // 2. Rough shaking jolts must be suppressed by jolt cooldown
    hrTracker.reset()
    repeat(200) { i ->
      val jolt = if (i % 10 == 0) 0.24f else 0.02f
      hrTracker.feed(ts, gxRadPerSec = jolt, gyRadPerSec = -jolt * 0.5f, gzRadPerSec = 0f, dtSec = 0.02f)
      ts += 20L
    }
    assertEquals("Violent handling jolts must yield 0 cardiac beats", 0L, hrTracker.beatCount)

    // 3. Simulated 75 BPM real pulse (0.8s per beat) over 7.2s (~9 beats) advances beatCount cleanly
    hrTracker.reset()
    val beatsAt75Bpm = 75f / 60f
    var prevBeatCount = 0L
    val observedIntervalsMs = mutableListOf<Long>()
    var prevBeatTs = 0L
    repeat(360) { i ->
      val t = i * 0.02f
      val slowBreath = 0.015f * kotlin.math.sin(2.0 * kotlin.math.PI * 0.13 * t).toFloat()
      val phase = (t * beatsAt75Bpm) % 1f
      val gcg = if (phase < 0.075f) 0.015f * kotlin.math.sin(phase / 0.075f * kotlin.math.PI).toFloat() else 0f
      hrTracker.feed(ts, gxRadPerSec = slowBreath + gcg, gyRadPerSec = gcg * 0.4f, gzRadPerSec = 0f, dtSec = 0.02f)
      if (hrTracker.beatCount > prevBeatCount) {
        prevBeatCount = hrTracker.beatCount
        if (prevBeatTs > 0L) {
          observedIntervalsMs.add(hrTracker.lastBeatTimestampMs - prevBeatTs)
        }
        prevBeatTs = hrTracker.lastBeatTimestampMs
      }
      ts += 20L
    }

    val est = hrTracker.estimate()
    assertTrue(est.hasEnoughData)
    assertTrue("Expected >= 7 real-time beats in 7.2s at 75 BPM, got ${est.beatCount}", est.beatCount >= 7L)
    assertTrue("lastBeatTimestampMs must be recent", est.lastBeatTimestampMs > 50_000L)
    val avgInterval = observedIntervalsMs.average()
    assertTrue("Expected beat interval ~800ms (720..880ms), got $avgInterval", avgInterval in 720.0..880.0)
  }

  @Test
  fun evaluateBellyPracticeAlert_givesConcisePhaseActionPromptsWithoutFiller() {
    val settings = BellyAlertSettings(amplitudeSensitivityPct = 50, rhythmTolerancePct = 25, reminderCooldownSec = 10)

    // 1. Fast exhale (2.5s vs 7.0s target) with aligned inhale (1.8s vs 1.8s) -> action specifically on exhale
    val fastExhaleCycles = listOf(
      BellyBreathCycle(0L, 1_800L, 4_300L, 0f, 3.0f, 3.0f, 4.3f),
      BellyBreathCycle(4_300L, 6_100L, 8_600L, 0f, 3.0f, 3.0f, 4.3f)
    )
    val fastExhaleEval = evaluateBellyPracticeAlert(
      recentCycles = fastExhaleCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.8f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 8_600L,
      lastAlertAtMs = 0L,
      nowMs = 9_000L,
      settings = settings,
      guide = MeditationGuide.CHAKRA,
      targetInhaleSec = 1.8f,
      targetExhaleSec = 7.0f
    )
    assertEquals(BellyAlertType.RHYTHM_DRIFT, fastExhaleEval.alertType)
    assertEquals("Дышите медленнее на выдохе.", fastExhaleEval.spokenPrompt)
    assertEquals("Медленнее на выдохе", fastExhaleEval.statusLabel)
    assertFalse(fastExhaleEval.spokenPrompt.contains("Выровняйте", ignoreCase = true))
    assertFalse(fastExhaleEval.spokenPrompt.contains("Чакр", ignoreCase = true))

    // 2. Fast inhale (1.5s vs 6.8s target) with aligned exhale (1.8s vs 1.8s) -> action specifically on inhale
    val fastInhaleCycles = listOf(
      BellyBreathCycle(0L, 1_500L, 3_300L, 0f, 3.0f, 3.0f, 3.3f),
      BellyBreathCycle(3_300L, 4_800L, 6_600L, 0f, 3.0f, 3.0f, 3.3f)
    )
    val fastInhaleEval = evaluateBellyPracticeAlert(
      recentCycles = fastInhaleCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.6f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 6_600L,
      lastAlertAtMs = 0L,
      nowMs = 7_000L,
      settings = settings,
      guide = MeditationGuide.CHAKRA,
      targetInhaleSec = 6.8f,
      targetExhaleSec = 1.8f
    )
    assertEquals(BellyAlertType.RHYTHM_DRIFT, fastInhaleEval.alertType)
    assertEquals("Дышите медленнее на вдохе.", fastInhaleEval.spokenPrompt)

    // 3. Too slow exhale (9.8s vs 5.0s) -> speed up exhale
    val slowExhaleCycles = listOf(
      BellyBreathCycle(0L, 5_000L, 14_800L, 0f, 3.0f, 3.0f, 14.8f),
      BellyBreathCycle(14_800L, 19_800L, 29_600L, 0f, 3.0f, 3.0f, 14.8f)
    )
    val slowExhaleEval = evaluateBellyPracticeAlert(
      recentCycles = slowExhaleCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 10.0f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 29_600L,
      lastAlertAtMs = 0L,
      nowMs = 30_000L,
      settings = settings,
      guide = MeditationGuide.TURTLE,
      targetInhaleSec = 5.0f,
      targetExhaleSec = 5.0f
    )
    assertEquals("Дышите быстрее на выдохе.", slowExhaleEval.spokenPrompt)

    // 4. Shallow & stalled alerts -> concise "Сделайте глубокий вдох." without "низ живота" / "животом"
    val shallowEval = evaluateBellyPracticeAlert(
      recentCycles = listOf(
        BellyBreathCycle(0L, 4_000L, 8_000L, 0f, 0.7f, 0.7f, 8.0f),
        BellyBreathCycle(8_000L, 12_000L, 16_000L, 0f, 0.8f, 0.8f, 8.0f)
      ),
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.0f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 16_000L,
      lastAlertAtMs = 0L,
      nowMs = 17_000L,
      settings = settings,
      guide = MeditationGuide.OWL
    )
    assertEquals(BellyAlertType.SHALLOW_BELLY, shallowEval.alertType)
    assertEquals("Сделайте глубокий вдох.", shallowEval.spokenPrompt)
    assertFalse(shallowEval.spokenPrompt.contains("живот", ignoreCase = true))

    val stalledEval = evaluateBellyPracticeAlert(
      recentCycles = emptyList(),
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.0f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 0L,
      lastAlertAtMs = 0L,
      nowMs = 20_000L,
      settings = settings,
      guide = MeditationGuide.OWL
    )
    assertEquals(BellyAlertType.SHALLOW_BELLY, stalledEval.alertType)
    assertEquals("Сделайте глубокий вдох.", stalledEval.spokenPrompt)
    assertFalse(stalledEval.spokenPrompt.contains("живот", ignoreCase = true))
  }

  @Test
  fun bellyVoiceGuidancePause_enforcesCooldownAndFreshCycles() {
    // Default pause is 30s
    assertEquals(30, BellyAlertSettings().reminderCooldownSec)

    // Voice gate blocks overlap while speaking and enforces full silence pause after completion
    assertTrue(isBellyVoicePauseElapsed(lastSpokenOrDoneAtMs = 0L, isSpeakingNow = false, nowMs = 1_000L, minPauseMs = 30_000L))
    assertFalse(isBellyVoicePauseElapsed(lastSpokenOrDoneAtMs = 10_000L, isSpeakingNow = true, nowMs = 12_000L, minPauseMs = 5_000L))
    assertFalse(isBellyVoicePauseElapsed(lastSpokenOrDoneAtMs = 10_000L, isSpeakingNow = false, nowMs = 39_000L, minPauseMs = 30_000L))
    assertTrue(isBellyVoicePauseElapsed(lastSpokenOrDoneAtMs = 10_000L, isSpeakingNow = false, nowMs = 40_000L, minPauseMs = 30_000L))

    val settings = BellyAlertSettings(amplitudeSensitivityPct = 50, rhythmTolerancePct = 25, reminderCooldownSec = 30)

    // 1. Even if 35s passed since last alert, stale cycles that ended BEFORE lastAlertAtMs must NOT re-trigger voice
    val staleCycles = listOf(
      BellyBreathCycle(0L, 1_500L, 3_500L, 0f, 3.0f, 3.0f, 3.5f),
      BellyBreathCycle(3_500L, 5_000L, 7_000L, 0f, 3.0f, 3.0f, 3.5f)
    )
    val staleEval = evaluateBellyPracticeAlert(
      recentCycles = staleCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.8f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 40_000L,
      lastAlertAtMs = 8_000L,
      nowMs = 43_000L,
      settings = settings,
      guide = MeditationGuide.CHAKRA
    )
    assertEquals(BellyAlertType.RHYTHM_DRIFT, staleEval.alertType)
    assertFalse(staleEval.shouldEmitReminder)

    // 2. Fresh off-rhythm cycles after lastAlertAtMs still wait until the full 30s pause elapses
    val freshCycles = listOf(
      BellyBreathCycle(15_000L, 17_000L, 19_000L, 0f, 3.0f, 3.0f, 4.0f),
      BellyBreathCycle(19_000L, 21_000L, 23_000L, 0f, 3.0f, 3.0f, 4.0f)
    )
    val tooSoonEval = evaluateBellyPracticeAlert(
      recentCycles = freshCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.8f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 23_000L,
      lastAlertAtMs = 8_000L,
      nowMs = 25_000L, // only 17s since alert (< 30s pause)
      settings = settings,
      guide = MeditationGuide.CHAKRA
    )
    assertEquals(BellyAlertType.RHYTHM_DRIFT, tooSoonEval.alertType)
    assertFalse(tooSoonEval.shouldEmitReminder)

    // 3. Once full 30s pause AND 2 fresh cycles have passed, voice reminder emits again
    val allowedEval = evaluateBellyPracticeAlert(
      recentCycles = freshCycles,
      calibratedAmplitudeDeg = 3.0f,
      targetCycleSec = 8.8f,
      monitoringStartedAtMs = 0L,
      lastBreathActivityAtMs = 37_000L,
      lastAlertAtMs = 8_000L,
      nowMs = 38_500L, // 30.5s since alert (>= 30s pause) + 2 fresh cycles
      settings = settings,
      guide = MeditationGuide.CHAKRA
    )
    assertEquals(BellyAlertType.RHYTHM_DRIFT, allowedEval.alertType)
    assertTrue(allowedEval.shouldEmitReminder)
  }

  @Test
  fun computePerceptualAudioGain_followsQuadraticCurveAndSilencesNearZero() {
    assertEquals(0f, computePerceptualAudioGain(-0.5f), 1e-6f)
    assertEquals(0f, computePerceptualAudioGain(0f), 1e-6f)
    assertEquals(0f, computePerceptualAudioGain(0.001f), 1e-6f)
    assertEquals(0.25f, computePerceptualAudioGain(0.5f), 1e-5f)
    assertEquals(0.64f, computePerceptualAudioGain(0.8f), 1e-5f)
    assertEquals(1f, computePerceptualAudioGain(1f), 1e-5f)
    assertEquals(1f, computePerceptualAudioGain(1.5f), 1e-5f)

    // Strictly monotonic above zero floor
    val g20 = computePerceptualAudioGain(0.2f)
    val g50 = computePerceptualAudioGain(0.5f)
    val g90 = computePerceptualAudioGain(0.9f)
    assertTrue(g20 < g50 && g50 < g90)
  }

  @Test
  fun computeMeditationEffectiveVolume_respectsSliderCeilingEvenWithBreathSync() {
    // Sync off: bgMusicVolume clamped to min..max
    assertEquals(
      0.55f,
      computeMeditationEffectiveVolume(
        bgMusicVolume = 0.55f,
        minVolumeThreshold = 0.1f,
        maxVolumeThreshold = 0.9f,
        volumeSyncEnabled = false,
        scaleFraction = 0.2f
      ),
      1e-5f
    )
    // Default min threshold (0f) allows full mute at 0f
    assertEquals(
      0.0f,
      computeMeditationEffectiveVolume(
        bgMusicVolume = 0.0f,
        minVolumeThreshold = 0.0f,
        maxVolumeThreshold = 1.0f,
        volumeSyncEnabled = false,
        scaleFraction = 1.0f
      ),
      1e-5f
    )
    // Non-zero safe floor clamps bgMusicVolume up to minVolumeThreshold
    assertEquals(
      0.2f,
      computeMeditationEffectiveVolume(
        bgMusicVolume = 0.0f,
        minVolumeThreshold = 0.2f,
        maxVolumeThreshold = 0.8f,
        volumeSyncEnabled = false,
        scaleFraction = 1.0f
      ),
      1e-5f
    )

    // Sync on: slider acts as ceiling, so moving bgMusicVolume changes peak volume
    val fullInhaleLowSlider = computeMeditationEffectiveVolume(
      bgMusicVolume = 0.25f,
      minVolumeThreshold = 0.1f,
      maxVolumeThreshold = 0.9f,
      volumeSyncEnabled = true,
      scaleFraction = 1.0f
    )
    val fullInhaleHighSlider = computeMeditationEffectiveVolume(
      bgMusicVolume = 0.9f,
      minVolumeThreshold = 0.1f,
      maxVolumeThreshold = 0.9f,
      volumeSyncEnabled = true,
      scaleFraction = 1.0f
    )
    assertTrue(fullInhaleLowSlider < fullInhaleHighSlider)
    assertEquals(0.25f, fullInhaleLowSlider, 1e-5f)
    assertEquals(0.9f, fullInhaleHighSlider, 1e-5f)

    // Sync on with default min=0f and slider=0f stays completely silent across all breath phases
    val syncedMuted = computeMeditationEffectiveVolume(
      bgMusicVolume = 0f,
      minVolumeThreshold = 0.0f,
      maxVolumeThreshold = 1.0f,
      volumeSyncEnabled = true,
      scaleFraction = 0.5f
    )
    assertEquals(0f, syncedMuted, 1e-5f)

    // Sync on with min=0.2f rests at minLim on exhale and reaches slider ceiling on inhale
    assertEquals(
      0.2f,
      computeMeditationEffectiveVolume(
        bgMusicVolume = 0.6f,
        minVolumeThreshold = 0.2f,
        maxVolumeThreshold = 0.8f,
        volumeSyncEnabled = true,
        scaleFraction = 0.0f
      ),
      1e-5f
    )
    assertEquals(
      0.4f,
      computeMeditationEffectiveVolume(
        bgMusicVolume = 0.6f,
        minVolumeThreshold = 0.2f,
        maxVolumeThreshold = 0.8f,
        volumeSyncEnabled = true,
        scaleFraction = 0.5f
      ),
      1e-5f
    )
  }

  @Test
  fun innerGazeLevelsAndPrompts_coverAllFiveModesAndContourHints() {
    assertEquals(5, InnerGazeLevel.values().size)
    InnerGazeLevel.values().forEach { level ->
      val prompts = innerGazePromptsForLevel(level)
      assertTrue("Expected prompts for $level", prompts.isNotEmpty())
      prompts.forEach { item ->
        assertTrue(item.title.isNotBlank())
        assertTrue(item.lookHint.isNotBlank())
        assertTrue(item.scanHint.isNotBlank())
        assertTrue(item.detailCue.isNotBlank())
      }
    }
    assertEquals(InnerGazeLevel.CUSTOM_OBJECT, InnerGazeLevel.values().last())
  }

  @Test
  fun innerGazeContourScanCue_triggersMidHoldOnly() {
    assertFalse(computeInnerGazeContourScanCueTriggered(InnerGazePhase.LOOK_FIXATE, 0.9f))
    assertFalse(computeInnerGazeContourScanCueTriggered(InnerGazePhase.REST_PHASE, 0.9f))
    assertFalse(computeInnerGazeContourScanCueTriggered(InnerGazePhase.HOLD_DARK_SCREEN, 0.41f))
    assertTrue(computeInnerGazeContourScanCueTriggered(InnerGazePhase.HOLD_DARK_SCREEN, 0.42f))
    assertTrue(computeInnerGazeContourScanCueTriggered(InnerGazePhase.HOLD_DARK_SCREEN, 0.95f))
  }

  @Test
  fun innerGazeAttemptAndCustomObjectJson_roundTripAndResetDailyCounter() {
    val objects = listOf(
      InnerGazeCustomObject(
        id = "obj_1",
        title = "Моя чашка",
        source = InnerGazeCustomSource.CAMERA,
        localPath = "/tmp/cup.jpg",
        createdAtMs = 123456L
      ),
      InnerGazeCustomObject(
        id = "obj_2",
        title = "Яблоко",
        source = InnerGazeCustomSource.URL,
        localPath = "/tmp/apple.jpg",
        sourceUrl = "https://example.com/apple.jpg",
        createdAtMs = 789012L
      )
    )
    val json = serializeInnerGazeCustomObjectsJson(objects)
    val restored = deserializeInnerGazeCustomObjectsJson(json)
    assertEquals(objects, restored)

    val initialStats = InnerGazeProgressStats(
      todayDateIso = "2026-12-09",
      todayCount = 4,
      dailyGoal = 10,
      totalSessions = 12,
      bestHoldSec = 20,
      lastClarity = InnerGazeClarityRating.SILHOUETTE,
      lastObjectTitle = "Ложка"
    )
    val sameDay = recordInnerGazeAttempt(
      stats = initialStats,
      holdSec = 25,
      clarity = InnerGazeClarityRating.STEADY,
      objectTitle = "Чашка",
      todayDateIso = "2026-12-09"
    )
    assertEquals(5, sameDay.todayCount)
    assertEquals(13, sameDay.totalSessions)
    assertEquals(25, sameDay.bestHoldSec)
    assertEquals(InnerGazeClarityRating.STEADY, sameDay.lastClarity)

    val nextDay = recordInnerGazeAttempt(
      stats = sameDay,
      holdSec = 15,
      clarity = InnerGazeClarityRating.VIVID_DETAILS,
      objectTitle = "Яблоко",
      todayDateIso = "2026-12-10"
    )
    assertEquals(1, nextDay.todayCount)
    assertEquals(14, nextDay.totalSessions)
    assertEquals(25, nextDay.bestHoldSec)
    assertEquals("2026-12-10", nextDay.todayDateIso)
  }

  @Test
  fun externalMediaIntent_detectsPlaylistsAndValidatesSchemesSafely() {
    assertTrue(ExternalMediaIntent.isPlaylistFile("ambient.m3u", null))
    assertTrue(ExternalMediaIntent.isPlaylistFile("radio.M3U8", "application/octet-stream"))
    assertTrue(ExternalMediaIntent.isPlaylistFile("mix.pls", "text/plain"))
    assertTrue(ExternalMediaIntent.isPlaylistFile("playlist_without_ext", "audio/x-mpegurl"))
    assertTrue(ExternalMediaIntent.isPlaylistFile("playlist_without_ext", "audio/x-scpls"))
    assertFalse(ExternalMediaIntent.isPlaylistFile("song.mp3", "audio/mpeg"))
    assertFalse(ExternalMediaIntent.isPlaylistFile("notes.txt", "text/plain"))

    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("https://stream.example.com/live.mp3"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("http://radio.example.com:8000/stream"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("content://media/external/audio/media/42"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("file:///storage/emulated/0/Music/track.mp3"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("/storage/emulated/0/Music/track.mp3"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("javascript:alert(1)"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("data:text/plain;base64,SGVsbG8="))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("   "))

    assertEquals("Track 1 Live", ExternalMediaIntent.sanitizeStorageField("Track|1\nLive\r"))
    assertEquals("Unknown", ExternalMediaIntent.sanitizeStorageField("|| \n"))
  }

  @Test
  fun musicPlayerState_roundTripsLastPlaybackAndPerPlaylistEqProfiles() {
    val audiobookEq = PlaylistEqProfile(
      enabled = true,
      presetIndex = -1,
      bandLevels = mapOf("0" to -300, "2" to 450),
      advancedPreset = "Vocal Boost",
      advancedPreampMb = 100,
      advancedBandLevels = listOf(-400, 0, 500)
    )
    val radioEq = PlaylistEqProfile(
      enabled = true,
      presetIndex = 2,
      bandLevels = mapOf("0" to 200, "4" to 300),
      advancedPreset = "Bass & Air"
    )
    val state = MusicPlayerSavedState(
      activePlaylistName = "Аудиокнига",
      lastTrackId = "track-42",
      lastPositionMs = 185_500L,
      eqProfiles = mapOf(
        normalizePlaylistEqKey("Аудиокнига") to audiobookEq,
        normalizePlaylistEqKey("Радио онлайн") to radioEq
      ),
      favoriteTrackIds = listOf("track-7", "track-42"),
      sortMode = TrackSortMode.LONGEST_FIRST.key,
      trackAddedAtMs = mapOf("track-7" to 1_700_000_000_000L, "track-42" to 1_700_000_100_000L),
      trackDateMs = mapOf("track-42" to 1_650_000_000_000L)
    )

    val json = serializeMusicPlayerState(state)
    val restored = deserializeMusicPlayerState(json)

    assertEquals("Аудиокнига", restored.activePlaylistName)
    assertEquals("track-42", restored.lastTrackId)
    assertEquals(185_500L, restored.lastPositionMs)
    assertEquals(audiobookEq, restored.eqProfiles["аудиокнига"])
    assertEquals(radioEq, restored.eqProfiles["радио онлайн"])
    assertEquals(listOf("track-7", "track-42"), restored.favoriteTrackIds)
    assertEquals(TrackSortMode.LONGEST_FIRST.key, restored.sortMode)
    assertEquals(1_700_000_100_000L, restored.trackAddedAtMs["track-42"])
    assertEquals(1_650_000_000_000L, restored.trackDateMs["track-42"])
    assertTrue(audiobookEq.hasCustomSettings())
    assertTrue(audiobookEq.hasAdvancedAdjustments())
    assertFalse(PlaylistEqProfile().hasCustomSettings())
    assertFalse(PlaylistEqProfile().hasAdvancedAdjustments())

    // Corrupt JSON falls back safely to defaults
    val fallback = deserializeMusicPlayerState("{not valid json")
    assertEquals("All Songs", fallback.activePlaylistName)
    assertNull(fallback.lastTrackId)
    assertEquals(0L, fallback.lastPositionMs)
    assertTrue(fallback.eqProfiles.isEmpty())
    assertTrue(fallback.favoriteTrackIds.isEmpty())
    assertEquals(TrackSortMode.DEFAULT.key, fallback.sortMode)
    assertTrue(fallback.trackAddedAtMs.isEmpty())
    assertTrue(fallback.trackDateMs.isEmpty())

    // Playlist restore handles built-in and deleted playlists gracefully
    val playlists = listOf(LocalPlaylist("Радио онлайн", listOf("1")))
    assertEquals("Радио онлайн", resolveRestoredPlaylistName("радио онлайн", playlists))
    assertEquals(FAVORITES_PLAYLIST_NAME, resolveRestoredPlaylistName("избранное", playlists))
    assertEquals("All Songs", resolveRestoredPlaylistName("Удалённый", playlists))
    assertEquals("All Songs", resolveRestoredPlaylistName("All Songs", playlists))
  }

  @Test
  fun trackSorting_handlesAllModesDatesStreamsAndLegacyFallback() {
    assertEquals(TrackSortMode.DEFAULT, TrackSortMode.fromKey("unknown_key"))
    assertEquals(TrackSortMode.RECENTLY_ADDED, TrackSortMode.fromKey("recently_added"))

    val y2020 = parseTrackDateTimestampMs("2020-01-15", null)
    val y2024 = parseTrackDateTimestampMs("20240601T120000Z", null)
    val y2018 = parseTrackDateTimestampMs(null, "2018")
    assertNotNull(y2020)
    assertNotNull(y2024)
    assertNotNull(y2018)
    assertTrue(y2024!! > y2020!! && y2020 > y2018!!)
    assertNull(parseTrackDateTimestampMs("not-a-date", "abcd"))

    val tracks = listOf(
      LocalTrack("t_old_legacy", "Legacy Old", "A", "/a.mp3", 180_000L, "MP3"),
      LocalTrack("t_stream", "Live Radio", "Radio", "https://example.com/live", 0L, "STREAM"),
      LocalTrack("t_short", "Short Clip", "A", "/s.mp3", 45_000L, "MP3"),
      LocalTrack("t_long", "Audiobook Ch1", "A", "/l.mp3", 3_600_000L, "MP3"),
      LocalTrack("t_mid_new_date", "New Release", "A", "/n.mp3", 210_000L, "MP3")
    )
    val addedAt = mapOf(
      "t_stream" to 1000L,
      "t_short" to 2000L,
      "t_long" to 3000L,
      "t_mid_new_date" to 2500L
    )
    val dateMs = mapOf(
      "t_short" to y2018!!,
      "t_long" to y2020,
      "t_mid_new_date" to y2024
    )
    val orderMap = tracks.withIndex().associate { (i, t) -> t.id to i }

    assertEquals(
      listOf("t_old_legacy", "t_stream", "t_short", "t_long", "t_mid_new_date"),
      sortTracksForDisplay(tracks, TrackSortMode.DEFAULT, addedAt, dateMs, orderMap).map { it.id }
    )
    assertEquals(
      listOf("t_long", "t_mid_new_date", "t_short", "t_stream", "t_old_legacy"),
      sortTracksForDisplay(tracks, TrackSortMode.RECENTLY_ADDED, addedAt, dateMs, orderMap).map { it.id }
    )
    assertEquals(
      listOf("t_mid_new_date", "t_long", "t_short", "t_stream", "t_old_legacy"),
      sortTracksForDisplay(tracks, TrackSortMode.NEWEST_FIRST, addedAt, dateMs, orderMap).map { it.id }
    )
    assertEquals(
      listOf("t_stream", "t_short", "t_long", "t_mid_new_date", "t_old_legacy"),
      sortTracksForDisplay(tracks, TrackSortMode.OLDEST_FIRST, addedAt, dateMs, orderMap).map { it.id }
    )
    assertEquals(
      listOf("t_long", "t_mid_new_date", "t_old_legacy", "t_short", "t_stream"),
      sortTracksForDisplay(tracks, TrackSortMode.LONGEST_FIRST, addedAt, dateMs, orderMap).map { it.id }
    )
    assertEquals(
      listOf("t_short", "t_old_legacy", "t_mid_new_date", "t_long", "t_stream"),
      sortTracksForDisplay(tracks, TrackSortMode.SHORTEST_FIRST, addedAt, dateMs, orderMap).map { it.id }
    )
  }

  @Test
  fun trackInfo_formatsLocationsSizesAndRoundTripsSourceMap() {
    assertEquals(
      "Внутренняя память/Music/Mix+Live/song.mp3",
      formatReadableSourceLocation("content://com.android.externalstorage.documents/document/primary%3AMusic%2FMix+Live%2Fsong.mp3")
    )
    assertEquals(
      "SD-карта (ABCD-1234)/Audio/book.mp3",
      formatReadableSourceLocation("content://com.android.externalstorage.documents/document/ABCD-1234%3AAudio%2Fbook.mp3")
    )
    assertEquals(
      "/storage/emulated/0/Download/demo.flac",
      formatReadableSourceLocation("file:///storage/emulated/0/Download/demo.flac")
    )
    assertEquals(
      "/storage/emulated/0/Music/track.mp3",
      formatReadableSourceLocation("content://com.android.providers.downloads.documents/document/raw%3A%2Fstorage%2Femulated%2F0%2FMusic%2Ftrack.mp3")
    )
    assertEquals(
      "https://ice1.somafm.com/spacestation-128-mp3",
      formatReadableSourceLocation("https://ice1.somafm.com/spacestation-128-mp3")
    )

    assertEquals(
      "/data/user/0/com.romanmod.chronos/files/music",
      resolveTrackParentFolder("/data/user/0/com.romanmod.chronos/files/music/123_song.mp3")
    )
    assertEquals(
      "https://ice1.somafm.com",
      resolveTrackParentFolder("https://ice1.somafm.com/spacestation-128-mp3")
    )

    assertEquals("—", formatFileSizeBytes(0L))
    assertEquals("512 Б", formatFileSizeBytes(512L))
    assertEquals("2 КБ", formatFileSizeBytes(2048L))
    assertEquals("1.5 МБ", formatFileSizeBytes(1_572_864L))
    assertEquals("—", formatTrackInfoDate(null))
    assertTrue(formatTrackInfoDate(1_700_000_000_000L).contains("2023"))

    val state = MusicPlayerSavedState(
      trackSourceLocations = mapOf("t1" to "Внутренняя память/Music/t1.mp3")
    )
    val restored = deserializeMusicPlayerState(serializeMusicPlayerState(state))
    assertEquals("Внутренняя память/Music/t1.mp3", restored.trackSourceLocations["t1"])
  }

  @Test
  fun dualOutput_clampsDelaysComputesPositionsAndRoundTripsState() {
    assertEquals(DualOutputRoutingMode.PREFERRED_SPEAKER, DualOutputRoutingMode.fromKey("invalid"))
    assertEquals(DualOutputRoutingMode.ALARM_CHANNEL, DualOutputRoutingMode.fromKey("alarm_channel"))
    assertEquals(DualOutputRoutingMode.RINGTONE_CHANNEL, DualOutputRoutingMode.fromKey("ringtone_channel"))

    assertEquals(0, computeClampedDualSpeakerDelayMs(-50))
    assertEquals(180, computeClampedDualSpeakerDelayMs(180))
    assertEquals(1500, computeClampedDualSpeakerDelayMs(3000))

    assertEquals(0L, computeDualOutputSpeakerPositionMs(100L, 180, 60_000L))
    assertEquals(820L, computeDualOutputSpeakerPositionMs(1000L, 180, 60_000L))
    assertEquals(59_800L, computeDualOutputSpeakerPositionMs(60_000L, 0, 60_000L))

    val state = MusicPlayerSavedState(
      dualOutputEnabled = true,
      dualOutputRoutingMode = DualOutputRoutingMode.ALARM_CHANNEL.key,
      dualOutputSpeakerDelayMs = 240,
      dualOutputSpeakerVolume = 0.65f
    )
    val restored = deserializeMusicPlayerState(serializeMusicPlayerState(state))
    assertTrue(restored.dualOutputEnabled)
    assertEquals(DualOutputRoutingMode.ALARM_CHANNEL.key, restored.dualOutputRoutingMode)
    assertEquals(240, restored.dualOutputSpeakerDelayMs)
    assertEquals(0.65f, restored.dualOutputSpeakerVolume, 0.001f)
  }

  @Test
  fun compass_normalizesSmoothsAndMapsRussianCardinals() {
    assertEquals(0f, normalizeAzimuthDeg(360f), 0.001f)
    assertEquals(350f, normalizeAzimuthDeg(-10f), 0.001f)
    assertEquals(15f, normalizeAzimuthDeg(375f), 0.001f)

    // Shortest-arc smoothing crosses 355 -> 5 through 0, not backward through 180
    val crossedUp = smoothAzimuthDeg(355f, 5f, alpha = 0.5f)
    assertEquals(0f, crossedUp, 0.01f)
    val crossedDown = smoothAzimuthDeg(5f, 355f, alpha = 0.5f)
    assertEquals(0f, crossedDown, 0.01f)

    assertEquals("С", azimuthToRussianCardinal(0f))
    assertEquals("С", azimuthToRussianCardinal(355f))
    assertEquals("СВ", azimuthToRussianCardinal(45f))
    assertEquals("В", azimuthToRussianCardinal(90f))
    assertEquals("ЮВ", azimuthToRussianCardinal(135f))
    assertEquals("Ю", azimuthToRussianCardinal(180f))
    assertEquals("ЮЗ", azimuthToRussianCardinal(225f))
    assertEquals("З", azimuthToRussianCardinal(270f))
    assertEquals("СЗ", azimuthToRussianCardinal(315f))

    assertEquals("Север", azimuthToRussianFullCardinal(2f))
    assertEquals("Юг", azimuthToRussianFullCardinal(182f))
    assertFalse(formatCompassAccuracy(3).second)
    assertTrue(formatCompassAccuracy(1).second)
    assertTrue(formatCompassAccuracy(0).second)
  }

  @Test
  fun auditSecurityHelpers_confinePathsSanitizeNamesAndBlockUnsafeUrls() {
    // Playlist entry validation: allow valid radio/media entries, block app-private/system/traversal paths
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("https://stream.example.com/radio.mp3"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("http://stream.example.com:8000/live"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("content://media/external/audio/media/42"))
    assertTrue(ExternalMediaIntent.isAllowedPlaylistEntry("/storage/emulated/0/Music/track.mp3"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("/data/data/com.romanmod.chronos/files/local_tracks.txt"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("/data/user/0/com.romanmod.chronos/shared_prefs/chronos_settings.xml"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("file:///data/data/com.romanmod.chronos/files/local_tracks.txt"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("/storage/emulated/0/Music/../../etc/passwd"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("file:///storage/emulated/0/../data/secret"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("javascript:alert(1)"))
    assertFalse(ExternalMediaIntent.isAllowedPlaylistEntry("intent://evil"))

    // Filename sanitization
    assertEquals("track_1_.mp3", ExternalMediaIntent.sanitizeFileName("../../evil/track|1?.mp3"))
    assertEquals("audio_track", ExternalMediaIntent.sanitizeFileName("..."))
    assertTrue(ExternalMediaIntent.sanitizeFileName("a".repeat(250) + ".mp3").length <= 120)

    // File confinement & confined deletion
    val root = java.nio.file.Files.createTempDirectory("chronos_audit_test").toFile()
    try {
      val musicDir = java.io.File(root, "music").apply { mkdirs() }
      val insideFile = java.io.File(musicDir, "song.mp3").apply { writeText("audio") }
      val outsideFile = java.io.File(root, "secret.txt").apply { writeText("keep") }
      val prefixTrickDir = java.io.File(root, "music_evil").apply { mkdirs() }
      val prefixTrickFile = java.io.File(prefixTrickDir, "other.mp3").apply { writeText("keep") }

      assertTrue(ExternalMediaIntent.isFileInsideDir(insideFile, musicDir))
      assertFalse(ExternalMediaIntent.isFileInsideDir(outsideFile, musicDir))
      assertFalse(ExternalMediaIntent.isFileInsideDir(prefixTrickFile, musicDir))
      assertFalse(ExternalMediaIntent.deleteFileInsideDir(outsideFile.absolutePath, musicDir))
      assertFalse(ExternalMediaIntent.deleteFileInsideDir(prefixTrickFile.absolutePath, musicDir))
      assertTrue(outsideFile.exists())
      assertTrue(prefixTrickFile.exists())
      assertTrue(ExternalMediaIntent.deleteFileInsideDir(insideFile.absolutePath, musicDir))
      assertFalse(insideFile.exists())
    } finally {
      root.deleteRecursively()
    }

    // Bounded stream copy / read
    val small = "hello".toByteArray()
    val copied = ExternalMediaIntent.readBytesWithLimit(java.io.ByteArrayInputStream(small), 10L)
    assertArrayEquals(small, copied)
    var exceeded = false
    try {
      ExternalMediaIntent.readBytesWithLimit(java.io.ByteArrayInputStream(ByteArray(32)), 16L)
    } catch (_: IllegalArgumentException) {
      exceeded = true
    }
    assertTrue("Expected stream limiter to reject oversized input", exceeded)

    // Remote image URL guard blocks loopback/metadata/non-http schemes
    assertFalse(ExternalMediaIntent.isSafeRemoteImageUrl("http://127.0.0.1/img.png"))
    assertFalse(ExternalMediaIntent.isSafeRemoteImageUrl("http://localhost:8080/img.png"))
    assertFalse(ExternalMediaIntent.isSafeRemoteImageUrl("http://169.254.169.254/latest/meta-data/"))
    assertFalse(ExternalMediaIntent.isSafeRemoteImageUrl("http://0.0.0.0/img.png"))
    assertFalse(ExternalMediaIntent.isSafeRemoteImageUrl("file:///etc/passwd"))
    assertFalse(ExternalMediaIntent.isSafeRemoteImageUrl("javascript:alert(1)"))

    // Storage field sanitization strips delimiters
    assertEquals("Song Title", ExternalMediaIntent.sanitizeStorageField("Song|Title\n"))
  }
}



