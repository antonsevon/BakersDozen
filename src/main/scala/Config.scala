import scalafx.scene.image.Image
  
enum GameState:
  case MainMenu, LevelSelect, DifficultySelect, Playing, GameOver, Won
  
case class Level(id: Int, name: String, file: String, val startMoney: Int, thumbnail: Image, var x: Double, var y: Double):
  val thumbnailWidth = 1280 / 6
  val thumbnailHeight = 720 / 6

object Config:
  val fps = 60
  val playerHP = 10
  val animationSpeed = 15
  val defaultWidth = 1280
  val defaultHeight = 720
  val tileSize = defaultWidth / 16