import scalafx.scene.image.Image
  
enum GameState:
  case MainMenu, LevelSelect, Playing, GameOver, Won
case class Level(id: Int, name: String, file: String, val startMoney: Int, thumbnail: Image)

object Config:
  val tileSize = 64
  val fps = 60
  val playerHP = 10
  val animationSpeed = 15