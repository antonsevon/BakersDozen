import Config.{aspectRatio, tileSize}
import GameState.{DifficultySelect, LevelSelect, Playing}
import TileType.{Grass, Tower}
import TowerType.{EggTimer, FlourMortar, PipingBag, RollingPin, SprinkleGun}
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

  private lazy val buildMenu = BuildMenu()
  private lazy val towerMenu = TowerMenu()
  private lazy val renderer = new Renderer(Config.defaultWidth, Config.defaultHeight)

  private var resultSaved = false

  private lazy val levels = Array(
    Level(1, "Level 1", "level1.json", 400, level1Thumbnail),
    Level(2, "Level 2", "level2.json", 300, level2Thumbnail),
    Level(3, "Level 3", "level3.json", 300, level2Thumbnail),
  )

  private var currentLevel: Option[(Level, Double)] = None

  def start() =

    val root = new BorderPane {
      center = renderer.canvas
    }

    renderer.canvas.width <== root.width
    renderer.canvas.height <== root.height


    stage = new JFXApp3.PrimaryStage:
      title = "Baker's Dozen"
      scene = new Scene(root, Config.defaultWidth, Config.defaultHeight)
      minWidth = Config.defaultWidth / 2
      minHeight = Config.defaultHeight / 2

    var resizing = false

    stage.widthProperty().addListener( (_, _, newWidth) =>
      if !resizing then
        resizing = true
        val targetHeight = newWidth.doubleValue() / aspectRatio

        if Math.abs(stage.getHeight - targetHeight) > 1.0 then
          stage.setHeight(targetHeight)

        resizing = false
    )

    stage.heightProperty().addListener( (_, _, newHeight) =>
      if !resizing then
        resizing = true
        val targetWidth = newHeight.doubleValue() * aspectRatio

        if Math.abs(stage.getWidth - targetWidth) > 1.0 then
          stage.setWidth(targetWidth)

        resizing = false
    )

    mouseInput()

    def loadLevel(level: Level) =
      currentEngine = Some(new GameEngine(level))
      currentState = GameState.Playing

    def startLevel(level: Level, difficulty: Double) =
      resultSaved = false
      val engine = new GameEngine(level)

      engine.difficultyMult = difficulty
      currentEngine = Some(engine)
      currentState = GameState.Playing

    // Handles mouse input
    def mouseInput() =
      var selectedLevel: Option[Level] = None

      renderer.canvas.onMouseClicked = (e) => {
        val (targetW, targetH) =
          currentState match
            case Playing =>
              currentEngine.map( engine =>
                ( (engine.mapManager.width * tileSize).toDouble, (engine.mapManager.heigth * tileSize).toDouble )
              ).getOrElse((Config.defaultWidth.toDouble, Config.defaultHeight.toDouble))
            case _ =>
              (Config.defaultWidth.toDouble, Config.defaultHeight.toDouble)

        val (mouseX, mouseY) = renderer.screenToGame(e.x, e.y, targetW, targetH)

        currentState match
          case LevelSelect =>
            currentLevel = None
            handleLevelSelect(mouseX, mouseY, levels).foreach( level =>
              selectedLevel = Some(level)
              currentState = DifficultySelect
            )

          case DifficultySelect =>
            openDifficultySelect(mouseX, mouseY, selectedLevel)

          case Playing =>
            currentEngine.foreach( engine =>
              val buttonX = Config.defaultWidth - Config.tileSize * 2

              if !engine.isPaused &&
                 mouseX >= buttonX && mouseX <= buttonX + Config.tileSize &&
                 mouseY >= 0 && mouseY <= Config.tileSize then
                engine.isPaused = true
              else
                gameClick(engine, mouseX, mouseY)
            )
          case _ => ()
      }

    def handleLevelSelect(mouseX: Double, mouseY: Double, levels: Array[Level]) =
      levels.find( level =>
        mouseX >= level.x && mouseX <= level.x + level.thumbnailWidth &&
          mouseY >= level.y && mouseY <= level.y + level.thumbnailHeight
      )

    def openDifficultySelect(mouseX: Double, mouseY: Double, selectedLevel: Option[Level]) =
      val panelX = Config.centerX - basicPanel.width.value / 2
      val panelY = Config.centerY - basicPanel.height.value / 2

      if mouseX >= panelX && mouseX <= panelX + basicPanel.width.value &&
        mouseY >= panelY && mouseY <= panelY + basicPanel.height.value then
        selectedLevel.foreach( level =>
          val normalX = Config.centerX - mediumRoast.width.value / 2
          val normalY = Config.centerY - (mediumRoast.height.value / 2) - 130 + Config.labelSpacing * 1.5
          val hardX = Config.centerX - burnt.width.value / 2
          val hardY = normalY + Config.labelSpacing

          if mouseX >= normalX && mouseX <= normalX + mediumRoast.width.value &&
            mouseY >= normalY && mouseY <= normalY + mediumRoast.height.value then
            currentLevel = Some((level, 1.0))
            startLevel(level, 1.0)
          else if mouseX >= hardX && mouseX <= hardX + burnt.width.value &&
            mouseY >= hardY && mouseY <= hardY + burnt.height.value then
            currentLevel = Some((level, Config.hardDifficultyMult))
            startLevel(level, Config.hardDifficultyMult)
        )
      else
        currentState = GameState.LevelSelect

    def openPauseMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      val panelX = Config.centerX - basicPanel.width.value / 2
      val panelY = Config.centerY - basicPanel.height.value / 2

      if mouseX >= panelX && mouseX <= panelX + basicPanel.width.value &&
        mouseY >= panelY && mouseY <= panelY + basicPanel.height.value then
        val resumeX = Config.centerX - resumeLabel.width.value / 2
        val resumeY = Config.centerY - (resumeLabel.height.value / 2) - 130 + Config.labelSpacing * 1.5
        val restartX = Config.centerX - restartLabel.width.value / 2
        val restartY = resumeY + Config.labelSpacing
        val quitX = Config.centerX - quitLabel.width.value / 2
        val quitY = restartY + Config.labelSpacing

        if mouseX >= resumeX && mouseX <= resumeX + resumeLabel.width.value &&
           mouseY >= resumeY && mouseY <= resumeY + resumeLabel.height.value then
          engine.isPaused = false
        else if mouseX >= restartX && mouseX <= restartX + restartLabel.width.value &&
                mouseY >= restartY && mouseY <= restartY + restartLabel.height.value then
          currentLevel.foreach( (lvl, diff) => startLevel(lvl, diff))
        else if mouseX >= quitX && mouseX <= quitX + quitLabel.width.value &&
                mouseY >= quitY && mouseY <= quitY + quitLabel.height.value then
          currentState = LevelSelect
      else
        engine.isPaused = false

    def openBuildMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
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
                buildMenu.activeTile.foreach( tile =>
                  val centerX = tile.col * Config.tileSize + Config.tileSize / 2.0
                  val centerY = tile.row * Config.tileSize + Config.tileSize / 2.0

                  val newTower = selectedTower match
                    case SprinkleGun => new SprinkleGun(centerX, centerY, tile.col, tile.row)
                    case PipingBag   => new PipingBag(centerX, centerY, tile.col, tile.row)
                    case RollingPin  => new RollingPin(centerX, centerY, tile.col, tile.row, engine)
                    case FlourMortar => new FlourMortar(centerX, centerY, tile.col, tile.row, engine)
                    case EggTimer    => new EggTimer(centerX, centerY, tile.col, tile.row, engine)

                  engine.towers += newTower
                  tile.placeTower(newTower)
                  engine.player.spendMoney(newTower.cost)
                )
          buildMenu.close()

    def openTowerMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      if towerMenu.isOpen then
        val menuWidth = towerMenu.totalWidth
        val height = towerMenu.buttonSize + towerMenu.padding * 2

          val insideMenu: Boolean =
            mouseX >= towerMenu.x && mouseX <= towerMenu.x + menuWidth &&
              mouseY >= towerMenu.y && mouseY <= towerMenu.y + height

          if insideMenu then
            val clickedIndex = ((mouseX - towerMenu.x) / (towerMenu.buttonSize + towerMenu.padding)).toInt

            towerMenu.activeTower.foreach( tower =>
              tower match
                case eggTimer: EggTimer =>
                  if clickedIndex == 0 then
                    eggTimer.activate(engine)
                  else if clickedIndex == 1 then
                    eggTimer.sell(engine)
                case normTower =>
                  val sellIndex = if towerMenu.upgradeAvail then 1 else 0

                  if clickedIndex == 0 && towerMenu.upgradeAvail then
                    val currentUpgradeCost = tower.upgradeCost
                    if engine.player.money >= currentUpgradeCost then
                      tower.upgrade()
                      engine.player.spendMoney(currentUpgradeCost)
                  else if clickedIndex == sellIndex then
                    normTower.sell(engine)
            )

          towerMenu.close()

    // Handles in-game clicks
    def gameClick(engine: GameEngine, mouseX: Double, mouseY: Double) =
      if engine.isPaused then
        openPauseMenu(engine, mouseX, mouseY)
      else if buildMenu.isOpen then
        openBuildMenu(engine, mouseX, mouseY)
      else if towerMenu.isOpen then
        openTowerMenu(engine, mouseX, mouseY)

      else
        engine.mapManager.getTileAtPixel(mouseX, mouseY).foreach( tile =>
          tile.getTower(engine) match
            case Some(tower) =>
              if mouseY >= Config.defaultHeight / 4 - tile.tileSize / 2 then
                towerMenu.open(tower, true)
              else
                towerMenu.open(tower, false)

            case None if tile.tileType == Grass =>
              if mouseY >= Config.defaultHeight / 4 - tile.tileSize / 2 then
                buildMenu.open(tile, true)
              else
                buildMenu.open(tile, false)
            case _ => ()
        )

    def handleWin() =
      currentEngine.foreach( engine =>
        val levelID = engine.level.id
        val gotNormalWin = engine.difficultyMult >= 1
        val gotHardWin = engine.difficultyMult >= Config.hardDifficultyMult
        val gotNoSales = !engine.towerSold

        val currentSave = Save.load()

        val existing = currentSave.levels.getOrElse(levelID, Achievement())
        val updated = Achievement(
          existing.normalWin || gotNormalWin,
          existing.noSales || gotNoSales,
          existing.hardWin || gotHardWin
        )

        val updatedSave = currentSave.copy(currentSave.levels + (levelID -> updated))

        Save.save(updatedSave)
      )


    // Updates the game 60 times a second
    // Calls on the "update" methods
    val timer = AnimationTimer( _ =>
      currentEngine foreach( engine =>
        if !engine.isPaused then
          engine.update()

        if engine.hasWon && !resultSaved then
          handleWin()
          resultSaved = true
        )

      renderer.render(currentState, currentEngine, buildMenu, towerMenu, levels)
    )
    timer.start()

end Main