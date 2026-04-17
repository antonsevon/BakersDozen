package utilities

import scalafx.scene.image.{Image, WritableImage}
import scalafx.scene.paint.Color

import scala.util.Try

private def load(source: String): Image =
  Try(Image(getClass.getResource(source).toExternalForm)).getOrElse(new WritableImage(1, 1))

// Grass
val grassImage = load("/graphics/grass.png")

// Paths
val pathHorizontal = load("/graphics/path_horizontal.png")
val pathVertical = load("/graphics/path_vertical.png")
val pathTurnLU = load("/graphics/path_turn_lu.png")
val pathTurnLD = load("/graphics/path_turn_ld.png")
val pathTurnUR = load("/graphics/path_turn_ur.png")
val pathTurnDR = load("/graphics/path_turn_dr.png")
val pathEndU = load("/graphics/path_end_u.png")
val pathEndD = load("/graphics/path_end_d.png")
val pathEndL = load("/graphics/path_end_l.png")
val pathEndR = load("/graphics/path_end_r.png")

// Obstacles

// Large obstacle
val rockRU = load("/graphics/rock_ru.png")
val rockRD = load("/graphics/rock_rd.png")
val rockLD = load("/graphics/rock_ld.png")
val rockLU = load("/graphics/rock_lu.png")

// Single obstacle
val rockSingle = load("/graphics/rock_s.png")

// Enemies

// Doughnut
val doughnut1 = load("/graphics/doughnut_1.png")
val doughnut2 = load("/graphics/doughnut_2.png")
val doughnut3 = load("/graphics/doughnut_3.png")
val doughnut4 = load("/graphics/doughnut_2.png")

// Croissant
val croissant1 = load("/graphics/croissant_1.png")
val croissant2 = load("/graphics/croissant_2.png")
val croissant3 = load("/graphics/croissant_3.png")
val croissant4 = load("/graphics/croissant_2.png")

// Ice cream
val iceCream1 = load("/graphics/icecream_1.png")
val iceCream2 = load("/graphics/icecream_2.png")
val iceCream3 = load("/graphics/icecream_3.png")
val iceCream4 = load("/graphics/icecream_4.png")


// Towers

val gunBottom = load("/graphics/sprinklegun_bottom.png")

// Sprinkle gun
// Level 1
val sprinkleGun1_lvl1 = load("/graphics/sprinklegun_top_1.png")
val sprinkleGun2_lvl1 = load("/graphics/sprinklegun_top_2.png")
val sprinkleGun3_lvl1 = load("/graphics/sprinklegun_top_3.png")
val sprinkleGun4_lvl1 = load("/graphics/sprinklegun_top_2.png")

// Level 2
val sprinkleGun1_lvl2 = load("/graphics/sprinklegun_top_1_level2.png")
val sprinkleGun2_lvl2 = load("/graphics/sprinklegun_top_2_level2.png")
val sprinkleGun3_lvl2 = load("/graphics/sprinklegun_top_3_level2.png")
val sprinkleGun4_lvl2 = load("/graphics/sprinklegun_top_2_level2.png")

// Level 3
val sprinkleGun1_lvl3 = load("/graphics/sprinklegun_top_1_level3.png")
val sprinkleGun2_lvl3 = load("/graphics/sprinklegun_top_2_level3.png")
val sprinkleGun3_lvl3 = load("/graphics/sprinklegun_top_3_level3.png")
val sprinkleGun4_lvl3 = load("/graphics/sprinklegun_top_2_level3.png")


// Piping bag
// Level 1
val pipingBag1_lvl1 = load("/graphics/pipingbag_top_1.png")
val pipingBag2_lvl1 = load("/graphics/pipingbag_top_2.png")
val pipingBag3_lvl1 = load("/graphics/pipingbag_top_3.png")
val pipingBag4_lvl1 = load("/graphics/pipingbag_top_2.png")

// Level 2
val pipingBag1_lvl2 = load("/graphics/pipingbag_top_1_level2.png")
val pipingBag2_lvl2 = load("/graphics/pipingbag_top_2_level2.png")
val pipingBag3_lvl2 = load("/graphics/pipingbag_top_3_level2.png")
val pipingBag4_lvl2 = load("/graphics/pipingbag_top_2_level2.png")

// Level 3
val pipingBag1_lvl3 = load("/graphics/pipingbag_top_1_level3.png")
val pipingBag2_lvl3 = load("/graphics/pipingbag_top_2_level3.png")
val pipingBag3_lvl3 = load("/graphics/pipingbag_top_3_level3.png")
val pipingBag4_lvl3 = load("/graphics/pipingbag_top_2_level3.png")

// Rolling pin
// Level 1
val rollingPin1_lvl1 = load("/graphics/rollingpin_1_level1.png")
val rollingPin2_lvl1 = load("/graphics/rollingpin_2_level1.png")
val rollingPin3_lvl1 = load("/graphics/rollingpin_3_level1.png")
val rollingPin4_lvl1 = load("/graphics/rollingpin_4_level1.png")
val rollingPin5_lvl1 = load("/graphics/rollingpin_5_level1.png")
val rollingPin6_lvl1 = load("/graphics/rollingpin_6_level1.png")

// Level 2
val rollingPin1_lvl2 = load("/graphics/rollingpin_1_level2.png")
val rollingPin2_lvl2 = load("/graphics/rollingpin_2_level2.png")
val rollingPin3_lvl2 = load("/graphics/rollingpin_3_level2.png")
val rollingPin4_lvl2 = load("/graphics/rollingpin_4_level2.png")
val rollingPin5_lvl2 = load("/graphics/rollingpin_5_level2.png")
val rollingPin6_lvl2 = load("/graphics/rollingpin_6_level2.png")

// Level 3
val rollingPin1_lvl3 = load("/graphics/rollingpin_1_level3.png")
val rollingPin2_lvl3 = load("/graphics/rollingpin_2_level3.png")
val rollingPin3_lvl3 = load("/graphics/rollingpin_3_level3.png")
val rollingPin4_lvl3 = load("/graphics/rollingpin_4_level3.png")
val rollingPin5_lvl3 = load("/graphics/rollingpin_5_level3.png")
val rollingPin6_lvl3 = load("/graphics/rollingpin_6_level3.png")

// Flour Mortar
// Level 1
val flourMortar1_lvl1 = load("/graphics/flourmortar_1_level1.png")
val flourMortar2_lvl1 = load("/graphics/flourmortar_2_level1.png")
val flourMortar3_lvl1 = load("/graphics/flourmortar_3_level1.png")
val flourMortar4_lvl1 = load("/graphics/flourmortar_4_level1.png")
val flourMortar5_lvl1 = load("/graphics/flourmortar_5_level1.png")
val flourMortar6_lvl1 = load("/graphics/flourmortar_6_level1.png")

// Level 2
val flourMortar1_lvl2 = load("/graphics/flourmortar_1_level2.png")
val flourMortar2_lvl2 = load("/graphics/flourmortar_2_level2.png")
val flourMortar3_lvl2 = load("/graphics/flourmortar_3_level2.png")
val flourMortar4_lvl2 = load("/graphics/flourmortar_4_level2.png")
val flourMortar5_lvl2 = load("/graphics/flourmortar_5_level2.png")
val flourMortar6_lvl2 = load("/graphics/flourmortar_6_level2.png")

// Level 3
val flourMortar1_lvl3 = load("/graphics/flourmortar_1_level3.png")
val flourMortar2_lvl3 = load("/graphics/flourmortar_2_level3.png")
val flourMortar3_lvl3 = load("/graphics/flourmortar_3_level3.png")
val flourMortar4_lvl3 = load("/graphics/flourmortar_4_level3.png")
val flourMortar5_lvl3 = load("/graphics/flourmortar_5_level3.png")
val flourMortar6_lvl3 = load("/graphics/flourmortar_6_level3.png")

// Egg Timer
val eggTimer1 = load("/graphics/eggtimer_1.png")
val eggTimer2 = load("/graphics/eggtimer_2.png")
val eggTimer3 = load("/graphics/eggtimer_3.png")
val eggTimer4 = load("/graphics/eggtimer_4.png")

// Test
val testTower = load("/graphics/testgun_top.png")

// Projectiles

// Rolling Pin
val pin1 = load("/graphics/pin1.png")
val pin2 = load("/graphics/pin2.png")
val pin3 = load("/graphics/pin3.png")
val pin4 = load("/graphics/pin4.png")

// Flour Bomb
val flourBomb1 = load("/graphics/flourbomb1.png")
val flourBomb2 = load("/graphics/flourbomb2.png")
val flourBomb3 = load("/graphics/flourbomb3.png")
val flourBomb4 = load("/graphics/flourbomb4.png")

// Effects

// Piping
val piping1 = load("/graphics/piping_1.png")
val piping2 = load("/graphics/piping_2.png")
val piping3 = load("/graphics/piping_3.png")
val piping4 = load("/graphics/piping_2.png")

// Death splash
val death1 = load("/graphics/death_1.png")
val death2 = load("/graphics/death_2.png")
val death3 = load("/graphics/death_3.png")
val death4 = load("/graphics/death_2.png")

// UI

// Gradient
val gradient = load("/graphics/border_gradient.png")

// Panels
val basicPanel = load("/graphics/panel_basic.png")
val buildPanel = load("/graphics/panel_buildMenu.png")
val towerMenu1Panel = load("/graphics/panel_towerMenu1.png")


//Labels
val difficultyLabel = load("/graphics/text_difficulty.png")
val pauseLabel = load("/graphics/text_paused.png")
val resumeLabel = load("/graphics/text_resume.png")
val restartLabel = load("/graphics/text_restart.png")
val quitLabel = load("/graphics/text_quit.png")
val levelsLabel = load("/graphics/text_levels.png")
val winLabel = load("/graphics/text_youwin.png")
val loseLabel = load("/graphics/text_youlost.png")

val mediumRoast = load("/graphics/text_mediumroast.png")
val burnt = load("/graphics/text_burnt.png")

// Selection
val selectedTile1 = load("/graphics/selected_tile_1.png")
val selectedTile2 = load("/graphics/selected_tile_2.png")
val selectedTile3 = load("/graphics/selected_tile_3.png")
val selectedTile4 = load("/graphics/selected_tile_4.png")

// Level thumbnails
val level1Thumbnail = load("/graphics/thumbnail_level1.png")
val level2Thumbnail = load("/graphics/thumbnail_level2.png")
val level3Thumbnail = load("/graphics/thumbnail_level3.png")

// Stars
val star = load("/graphics/star.png")
val starShadow = load("/graphics/star_shadow.png")

// Coin
val coin = load("/graphics/coin.png")

// Play & Pause
val playButton = load("/graphics/playButton.png")
val pauseButton = load("/graphics/pauseButton.png")

// Level Select Background
val bgLevelSelect = load("/graphics/background_levelselect.png")

// Sell & Upgrade
val sellIcon = load("/graphics/sell.png")
val upgradeIcon = load("/graphics/upgrade.png")
val maxIcon = load("/graphics/max.png")
val boostIcon = load("/graphics/boost.png")