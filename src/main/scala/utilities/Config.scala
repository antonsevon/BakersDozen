package utilities

import scalafx.scene.image.Image
  
enum GameState:
  case LevelSelect, DifficultySelect, Playing, Won, Lost
  
case class Level(id: Int, name: String, file: String, val startMoney: Int, thumbnail: Image):
  val thumbnailWidth = 1280 / 6
  val thumbnailHeight = 720 / 6
  var x: Double = id * (Config.defaultWidth / 3)
  var y: Double = id * (Config.defaultHeight / 3)
  
  // Returns the center x of the level thumbnail
  def centerX = (Config.defaultWidth / 3) / 2 + x
  
  // Returns the center y of the level thumbnail
  def centerY = (Config.defaultHeight / 3) / 2 + y

object Config:
  val fps = 60
  val animationSpeed = 15
  val defaultWidth = 1280
  val defaultHeight = 720
  val tileSize = defaultWidth / 16
  val hardDifficultyMult = 1.3
  
  val widthInCol = 16.0
  val heightInRow = 9.0
  val aspectRatio = 16.0 / 9.0

  val centerX = defaultWidth / 2
  val centerY = defaultHeight / 2

  val labelSpacing = 85

  // Sprite dimensions
  val panelW = 693
  val panelH = 560

  val buildMenuPanelW = 394
  val buildMenuPanelH = 145

  val towerMenu1PanelW = 214
  val towerMenu1PanelH = 145

  val winLabelW = 404
  val winLabelH = 86

  val lostLabelW = 419
  val lostLabelH = 82

  val levelsLabelW = 221
  val levelsLabelH = 63

  val restartLabelW = 254
  val restartLabelH = 63

  val pauseLabelW = 324
  val pauseLabelH = 80

  val resumeLabelW = 263
  val resumeLabelH = 63

  val quitLabelW = 148
  val quitLabelH = 76

  val difficultyLabelW = 424
  val difficultyLabelH = 100
  
  val easyLabelW = 467
  val easyLabelH = 67
  
  val hardLabelW = 208
  val hardLabelH = 64
  
  