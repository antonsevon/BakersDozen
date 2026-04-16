import scalafx.scene.image.Image
import scala.util.Try
import scalafx.scene.image.WritableImage

// Grass
val grassImage = Try(Image(getClass.getResource("/graphics/grass.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Paths
val pathHorizontal = Try(Image(getClass.getResource("/graphics/path_horizontal.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathVertical = Try(Image(getClass.getResource("/graphics/path_vertical.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathTurnLU = Try(Image(getClass.getResource("/graphics/path_turn_lu.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathTurnLD = Try(Image(getClass.getResource("/graphics/path_turn_ld.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathTurnUR = Try(Image(getClass.getResource("/graphics/path_turn_ur.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathTurnDR = Try(Image(getClass.getResource("/graphics/path_turn_dr.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathEndU = Try(Image(getClass.getResource("/graphics/path_end_u.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathEndD = Try(Image(getClass.getResource("/graphics/path_end_d.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathEndL = Try(Image(getClass.getResource("/graphics/path_end_l.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pathEndR = Try(Image(getClass.getResource("/graphics/path_end_r.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Obstacles

// Large obstacle
val rockRU = Try(Image(getClass.getResource("/graphics/rock_ru.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rockRD = Try(Image(getClass.getResource("/graphics/rock_rd.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rockLD = Try(Image(getClass.getResource("/graphics/rock_ld.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rockLU = Try(Image(getClass.getResource("/graphics/rock_lu.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Single obstacle
val rockSingle = Try(Image(getClass.getResource("/graphics/rock_s.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Enemies

// Doughnut
val doughnut1 = Try(Image(getClass.getResource("/graphics/doughnut_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val doughnut2 = Try(Image(getClass.getResource("/graphics/doughnut_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val doughnut3 = Try(Image(getClass.getResource("/graphics/doughnut_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val doughnut4 = Try(Image(getClass.getResource("/graphics/doughnut_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Croissant
val croissant1 = Try(Image(getClass.getResource("/graphics/croissant_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val croissant2 = Try(Image(getClass.getResource("/graphics/croissant_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val croissant3 = Try(Image(getClass.getResource("/graphics/croissant_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val croissant4 = Try(Image(getClass.getResource("/graphics/croissant_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Ice cream
val iceCream1 = Try(Image(getClass.getResource("/graphics/icecream_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val iceCream2 = Try(Image(getClass.getResource("/graphics/icecream_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val iceCream3 = Try(Image(getClass.getResource("/graphics/icecream_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val iceCream4 = Try(Image(getClass.getResource("/graphics/icecream_4.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))


// Towers

val gunBottom = Try(Image(getClass.getResource("/graphics/sprinklegun_bottom.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Sprinkle gun
// Level 1
val sprinkleGun1_lvl1 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun2_lvl1 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun3_lvl1 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun4_lvl1 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Level 2
val sprinkleGun1_lvl2 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_1_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun2_lvl2 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_2_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun3_lvl2 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_3_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun4_lvl2 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_2_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Level 3
val sprinkleGun1_lvl3 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_1_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun2_lvl3 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_2_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun3_lvl3 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_3_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val sprinkleGun4_lvl3 = Try(Image(getClass.getResource("/graphics/sprinklegun_top_2_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))


// Piping bag
// Level 1
val pipingBag1_lvl1 = Try(Image(getClass.getResource("/graphics/pipingbag_top_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag2_lvl1 = Try(Image(getClass.getResource("/graphics/pipingbag_top_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag3_lvl1 = Try(Image(getClass.getResource("/graphics/pipingbag_top_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag4_lvl1 = Try(Image(getClass.getResource("/graphics/pipingbag_top_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Level 2
val pipingBag1_lvl2 = Try(Image(getClass.getResource("/graphics/pipingbag_top_1_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag2_lvl2 = Try(Image(getClass.getResource("/graphics/pipingbag_top_2_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag3_lvl2 = Try(Image(getClass.getResource("/graphics/pipingbag_top_3_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag4_lvl2 = Try(Image(getClass.getResource("/graphics/pipingbag_top_2_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Level 3
val pipingBag1_lvl3 = Try(Image(getClass.getResource("/graphics/pipingbag_top_1_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag2_lvl3 = Try(Image(getClass.getResource("/graphics/pipingbag_top_2_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag3_lvl3 = Try(Image(getClass.getResource("/graphics/pipingbag_top_3_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pipingBag4_lvl3 = Try(Image(getClass.getResource("/graphics/pipingbag_top_2_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Rolling pin
// Level 1
val rollingPin1_lvl1 = Try(Image(getClass.getResource("/graphics/rollingpin_1_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rollingPin2_lvl1 = Try(Image(getClass.getResource("/graphics/rollingpin_2_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rollingPin3_lvl1 = Try(Image(getClass.getResource("/graphics/rollingpin_3_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rollingPin4_lvl1 = Try(Image(getClass.getResource("/graphics/rollingpin_4_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rollingPin5_lvl1 = Try(Image(getClass.getResource("/graphics/rollingpin_5_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val rollingPin6_lvl1 = Try(Image(getClass.getResource("/graphics/rollingpin_6_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Flour Mortar
// Level 1
val flourMortar_lvl1 = Try(Image(getClass.getResource("/graphics/flourmortar_1_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourMortar_lvl2 = Try(Image(getClass.getResource("/graphics/flourmortar_2_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourMortar_lvl3 = Try(Image(getClass.getResource("/graphics/flourmortar_3_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourMortar_lvl4 = Try(Image(getClass.getResource("/graphics/flourmortar_4_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourMortar_lvl5 = Try(Image(getClass.getResource("/graphics/flourmortar_5_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourMortar_lvl6 = Try(Image(getClass.getResource("/graphics/flourmortar_6_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))


// Egg Timer
val eggTimer1 = Try(Image(getClass.getResource("/graphics/eggtimer_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val eggTimer2 = Try(Image(getClass.getResource("/graphics/eggtimer_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val eggTimer3 = Try(Image(getClass.getResource("/graphics/eggtimer_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val eggTimer4 = Try(Image(getClass.getResource("/graphics/eggtimer_4.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Test
val testTower = Try(Image(getClass.getResource("/graphics/testgun_top.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Projectiles

// Rolling Pin
val pin1 = Try(Image(getClass.getResource("/graphics/pin1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pin2 = Try(Image(getClass.getResource("/graphics/pin2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pin3 = Try(Image(getClass.getResource("/graphics/pin3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pin4 = Try(Image(getClass.getResource("/graphics/pin4.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Flour Bomb
val flourBomb1 = Try(Image(getClass.getResource("/graphics/flourbomb1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourBomb2 = Try(Image(getClass.getResource("/graphics/flourbomb2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourBomb3 = Try(Image(getClass.getResource("/graphics/flourbomb3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val flourBomb4 = Try(Image(getClass.getResource("/graphics/flourbomb4.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Effects

// Piping
val piping1 = Try(Image(getClass.getResource("/graphics/piping_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val piping2 = Try(Image(getClass.getResource("/graphics/piping_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val piping3 = Try(Image(getClass.getResource("/graphics/piping_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val piping4 = Try(Image(getClass.getResource("/graphics/piping_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Death splash
val death1 = Try(Image(getClass.getResource("/graphics/death_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val death2 = Try(Image(getClass.getResource("/graphics/death_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val death3 = Try(Image(getClass.getResource("/graphics/death_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val death4 = Try(Image(getClass.getResource("/graphics/death_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// UI

// Gradient
val gradient = Try(Image(getClass.getResource("/graphics/border_gradient.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Panels
val basicPanel = Try(Image(getClass.getResource("/graphics/panel_basic.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val buildPanel = Try(Image(getClass.getResource("/graphics/panel_buildMenu.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val towerMenu1Panel = Try(Image(getClass.getResource("/graphics/panel_towerMenu1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))


//Labels
val difficultyLabel = Try(Image(getClass.getResource("/graphics/text_difficulty.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pauseLabel = Try(Image(getClass.getResource("/graphics/text_paused.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val resumeLabel = Try(Image(getClass.getResource("/graphics/text_resume.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val restartLabel = Try(Image(getClass.getResource("/graphics/text_restart.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val quitLabel = Try(Image(getClass.getResource("/graphics/text_quit.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val levelsLabel = Try(Image(getClass.getResource("/graphics/text_levels.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val winLabel = Try(Image(getClass.getResource("/graphics/text_youwin.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val loseLabel = Try(Image(getClass.getResource("/graphics/text_youlost.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

val mediumRoast = Try(Image(getClass.getResource("/graphics/text_mediumroast.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val burnt = Try(Image(getClass.getResource("/graphics/text_burnt.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Selection
val selectedTile1 = Try(Image(getClass.getResource("/graphics/selected_tile_1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val selectedTile2 = Try(Image(getClass.getResource("/graphics/selected_tile_2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val selectedTile3 = Try(Image(getClass.getResource("/graphics/selected_tile_3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val selectedTile4 = Try(Image(getClass.getResource("/graphics/selected_tile_4.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Level thumbnails
val level1Thumbnail = Try(Image(getClass.getResource("/graphics/thumbnail_level1.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val level2Thumbnail = Try(Image(getClass.getResource("/graphics/thumbnail_level2.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val level3Thumbnail = Try(Image(getClass.getResource("/graphics/thumbnail_level3.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Stars
val star = Try(Image(getClass.getResource("/graphics/star.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val starShadow = Try(Image(getClass.getResource("/graphics/star_shadow.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Coin
val coin = Try(Image(getClass.getResource("/graphics/coin.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Play & Pause
val playButton = Try(Image(getClass.getResource("/graphics/playButton.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val pauseButton = Try(Image(getClass.getResource("/graphics/pauseButton.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Level Select Background
val bgLevelSelect = Try(Image(getClass.getResource("/graphics/background_levelselect.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))

// Sell & Upgrade
val sellIcon = Try(Image(getClass.getResource("/graphics/sell.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val upgradeIcon = Try(Image(getClass.getResource("/graphics/upgrade.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val maxIcon = Try(Image(getClass.getResource("/graphics/max.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))
val boostIcon = Try(Image(getClass.getResource("/graphics/boost.png").toExternalForm)).
  getOrElse(new WritableImage(1, 1))