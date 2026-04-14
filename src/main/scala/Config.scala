import scalafx.scene.image.Image
  
enum GameState:
  case LevelSelect, DifficultySelect, Playing, GameOver, Won
  
case class Level(id: Int, name: String, file: String, val startMoney: Int, thumbnail: Image):
  val thumbnailWidth = 1280 / 6
  val thumbnailHeight = 720 / 6
  
  var x = id * (Config.defaultWidth / 3)
  var y = id * (Config.defaultHeight / 3)
  
  def centerX = (Config.defaultWidth / 3) / 2 + x
  def centerY = (Config.defaultHeight / 3) / 2 + y

object Config:
  val fps = 60
  val playerHP = 10
  val animationSpeed = 15
  val defaultWidth = 1280
  val defaultHeight = 720
  val tileSize = defaultWidth / 16
  val hardDifficultyMult = 1.3
  
  val aspectRatio = 16.0 / 9.0

  val centerX = defaultWidth / 2
  val centerY = defaultHeight / 2

  val labelSpacing = 85