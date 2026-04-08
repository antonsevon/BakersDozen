import GameState.{LevelSelect, Playing}
import TileType.Grass
import TowerType.{PipingBag, SprinkleGun}
import scalafx.Includes.*
import scalafx.animation.AnimationTimer
import scalafx.application.JFXApp3
import scalafx.geometry.Insets
import scalafx.scene.Scene
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.input.MouseEvent
import scalafx.scene.layout.{BorderPane, HBox, Pane, VBox}
import scalafx.scene.control.*

import scala.collection.mutable.Buffer
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

object Main extends JFXApp3:
  
  private var currentState = GameState.LevelSelect
  private var currentEngine: Option[GameEngine] = None
  private var isPaused = false

  private lazy val buildMenu = BuildMenu()
  private lazy val renderer = new Renderer(Config.defaultWidth, Config.defaultHeight)


  private val levels = Array(
    Level(1, "test1", "test.json", 200, null),
    Level(2, "test2", "test.json", 300, null)
  )

  // TODO: Make own class for the top menu bar

  def start() =

    val hpLabel = new Label("HP: --") {
    style = "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
    }
    val moneyLabel = new Label("Money: --") {
      style = "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
    }
    val waveLabel = new Label("Wave: --") {
      style = "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
    }

    // Pause button for pausing the game
    val pauseButton = new Button("Pause") { // TODO: Add images for pause and resume
      onAction = _ => {
        isPaused = !isPaused
        text = if isPaused then "Resume" else "Pause"
      }
    }

    // Top menu bar
    val menuBar = new HBox {
      spacing = 10
      padding = Insets(10)
      style = "-fx-background-color: #333; -fx-text-fill: white;"
      children = Seq(hpLabel, moneyLabel, waveLabel, pauseButton)
    }

    val root = new BorderPane {
      top = menuBar
      center = renderer.canvas
    }

    renderer.canvas.width <== root.width
    renderer.canvas.height <== root.height

    stage = new JFXApp3.PrimaryStage:
      title = "Baker's Dozen"
      scene = new Scene(root, Config.defaultWidth, Config.defaultHeight)
      minWidth = Config.defaultWidth / 2
      minHeight = Config.defaultHeight / 2

      val aspectRatio = 1.6 //Config.defaultWidth / Config.defaultHeight

    mouseInput()

    def loadLevel(level: Level) =
      currentEngine = Some(new GameEngine(level))
      currentState = GameState.Playing

    def startLevel(level: Level) =
      currentEngine = Some(new GameEngine(level))
      currentState = GameState.Playing

    // Handles mouse input
    def mouseInput() =
      renderer.canvas.onMouseClicked = (e) => {
        currentState match
          case LevelSelect =>
            startLevel(levels(0))
            // TODO: Check which level clicked on and start level
          case Playing =>
            currentEngine.foreach( engine =>
              val (x, y) = renderer.screenToGame(e.x, e.y, engine)
              gameClick(engine, x, y)
            )
          case _ => ()
      }

    // Handles in-game clicks
    def gameClick(engine: GameEngine, mouseX: Double, mouseY: Double) =
      if buildMenu.isOpen then
        val menuWidth = buildMenu.totalWidth

          val insideMenu: Boolean =
            mouseX >= buildMenu.x && mouseX <= buildMenu.x + menuWidth &&
              mouseY >= buildMenu.y && mouseY <= buildMenu.y + buildMenu.buttonSize

          if insideMenu then
            val clickedIndex = ((mouseX - buildMenu.x) / (buildMenu.buttonSize + buildMenu.padding)).toInt

            if clickedIndex >= 0 && clickedIndex < buildMenu.towerOptions.size then
              val selectedTower = buildMenu.towerOptions(clickedIndex)

              if engine.player.money >= selectedTower.cost then
                buildMenu.activeTile.foreach { tile =>
                  val centerX = tile.col * Config.tileSize + Config.tileSize / 2.0
                  val centerY = tile.row * Config.tileSize + Config.tileSize / 2.0

                  val newTower = selectedTower match
                    case SprinkleGun => new SprinkleGun(centerX, centerY)
                    case PipingBag   => new PipingBag(centerX, centerY)

                  engine.towers += newTower
                  tile.placeTower(newTower)
                  engine.player.spendMoney(newTower.cost)
                }
          buildMenu.close()
      else if !isPaused then
        engine.mapManager.getTileAtPixel(mouseX, mouseY).foreach { tile =>
          if tile.tileType == Grass then
            if mouseY >= Config.defaultHeight / 4 - tile.tileSize / 2 then buildMenu.open(tile, true)
            else buildMenu.open(tile, false)
        }

    def updateUI() =
      currentEngine match
        case Some(engine) =>
          hpLabel.text = s"HP: ${engine.player.HP}"
          moneyLabel.text = s"Money: ${engine.player.money}"
          waveLabel.text = s"Wave: ${engine.waveManager.waveIndex + 1} / ${engine.waveManager.waveAmount}"
        case None =>
          hpLabel.text = s"HP: --"
          moneyLabel.text = s"Money: --"
          waveLabel.text = s"Wave: --"


    // Updates the game 60 times a second
    // Calls on the "update" methods
    val timer = AnimationTimer( _ =>
      if !isPaused then
        currentEngine.foreach(_.update())

      updateUI()

      renderer.render(currentState, currentEngine, buildMenu, isPaused)
    )
    timer.start()

end Main