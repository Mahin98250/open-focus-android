# Product feature and verification matrix

This project aims for broad feature parity in user value and workflows with established digital-wellbeing tools, while retaining an original brand, original design and independently written implementation. It does not copy another app's source code or protected assets.

**Status definitions:** Planned = requirements identified; In progress = implementation exists but is incomplete or not yet verified; Implemented = code reviewed; Tested = automated checks and relevant Android-device verification passed.

## Screens — all screens now have Kotlin implementations

| Screen | File(s) | Status |
|---|---|---|
| Onboarding (animated intro, goal, priorities, app scan) | OnboardingScreen.kt | In progress |
| Permission setup | PermissionSetupScreen.kt | In progress |
| Overview / Home dashboard | OverviewScreen.kt | In progress |
| Focus Room (timer, Pomodoro, Strict Mode, sounds) | FocusRoomScreen.kt, PomodoroStore.kt, FocusTimerStore.kt | In progress |
| Strict Mode Guard overlay | StrictModeGuardScreen.kt | Implemented |
| App Garden (app blocker) | AppGardenScreen.kt, AppBlockStore.kt | In progress |
| Reels & Feed Controls | ReelsShortsBlockScreen.kt | Implemented |
| Schedules | SecondaryScreens.kt → ScheduleScreen, BlockScheduleStore.kt | In progress |
| Website Filter (local VPN) | WebsiteFilterScreen.kt, WebsiteFilterVpnService.kt, DnsPacketProcessor.kt | Implemented |
| Insights (session history + usage) | SecondaryScreens.kt → InsightsScreen, UsageStatsRepository.kt | In progress |
| Advanced Analytics (bar chart, subject breakdown) | AdvancedAnalyticsScreen.kt | Implemented |
| Growth & Streaks | SecondaryScreens.kt → GrowthScreen, FocusGrowthStats.kt | In progress |
| Planner | SecondaryScreens.kt → PlannerScreen, PlannerStore.kt | In progress |
| Focus Groups (group study room) | SecondaryScreens.kt → FocusTogetherScreen | In progress |
| Focus Groups Leaderboard | FocusGroupsLeaderboardScreen.kt | Implemented |
| Focus Sounds Player | FocusSoundPlayerScreen.kt, FocusSoundStore.kt | Implemented |
| Exam Countdown | ExamCountdownScreen.kt | Implemented |
| Theme Picker (aurora, ocean, purple, sunset, light) | ThemePickerScreen.kt, FocusGardenTheme.kt | Implemented |
| Appearance & Motion Preferences | ThemeMotionPrefsScreen.kt, AppPreferencesStore.kt | Implemented |
| Settings | SecondaryScreens.kt → SettingsScreen | In progress |
| Pro Paywall / Upgrade screen | ProPaywallScreen.kt, ProStore.kt | Implemented |

## Free vs Pro feature split

| Feature | Tier | Status |
|---|---|---|
| Core focus timer (manual) | Free | Implemented |
| Stopwatch mode | Free | Implemented |
| App blocking | Free | Implemented |
| Screen-time insights | Free | Implemented |
| Planner / task list | Free | Implemented |
| Weekly schedules | Free | Implemented |
| YouTube Study Mode | Free | Implemented |
| Aurora Green theme | Free | Implemented |
| Light theme | Free | Implemented |
| Pomodoro with auto-cycling | Pro | Implemented |
| Strict Mode (no early exit) | Pro | Implemented |
| Ocean Blue / Purple Dusk / Sunset Warm themes | Pro | Implemented |
| Lo-fi, Space, Binaural focus sounds | Pro | Implemented |
| Rain, White Noise, Nature, Café sounds | Free | Implemented |
| Exam countdown | Pro | Implemented |
| Reels & Shorts blocking | Pro | Implemented |
| Uninstall prevention | Pro | Planned |
| Split-screen & floating-window block | Pro | Planned |
| Website domain filtering (local VPN) | Pro | Implemented |
| Advanced analytics (bar chart, subject) | Pro | Implemented |
| Focus Groups leaderboard | Pro | Implemented |
| Pro paywall / upgrade flow | — | Implemented |

## Privacy, quality and release

| Requirement | Status |
|---|---|
| Offline-first core | In progress |
| No ads, subscriptions or paywalls | Product commitment (open-source builds grant Pro freely) |
| No mandatory account | Product commitment |
| Local export and deletion | In progress |
| Accessibility (TalkBack, contrast, motion) | In progress |
| Automated tests | In progress |
| GitHub Pages preview | Blocked (enable Pages in repo Settings → Source = GitHub Actions) |
| Android APK release | In progress |

## Navigation map (FocusGardenApp.kt routes)

home · focus · apps · schedules · reels · website_filter · planner · insights · growth · analytics · leaderboard · groups · exam_countdown · focus_sounds · theme_picker · settings · appearance · pro_paywall · permissions
