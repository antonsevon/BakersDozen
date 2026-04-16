import map.TileType.{Grass, Tower}
import engine.{GameEngine, Renderer}
import entities.{EggTimer, FlourMortar, PipingBag, RollingPin, SprinkleGun, TowerType}
import entities.TowerType.{EggTimer, FlourMortar, PipingBag, RollingPin, SprinkleGun}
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
import ui.{BuildMenu, TowerMenu}
import utilities.Config.{aspectRatio, tileSize}
import utilities.GameState.{DifficultySelect, LevelSelect, Lost, Playing, Won}
import utilities.{Achievement, Config, GameState, Level, Save, level1Thumbnail, level2Thumbnail, level3Thumbnail}

object Main extends JFXApp3:
  
  private var currentState = GameState.LevelSelect
  private var currentEngine: Option[GameEngine] = None

  private lazy val buildMenu = BuildMenu()
  private lazy val towerMenu = TowerMenu()
  private lazy val renderer = new Renderer(Config.defaultWidth, Config.defaultHeight)

  private var resultSaved = false

  private lazy val levels = Array(
    Level(1, "Doughnut Domain", "level1.json", 400, level1Thumbnail),
    Level(2, "Croissant Canyon", "level2.json", 300, level2Thumbnail),
    Level(3, "Ice Cream Island", "level3.json", 300, level3Thumbnail)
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
              if !engine.hasWon && engine.player.isAlive then
                val buttonX = Config.defaultWidth - Config.tileSize * 2

                if !engine.isPaused &&
                   mouseX >= buttonX && mouseX <= buttonX + Config.tileSize &&
                   mouseY >= 0 && mouseY <= Config.tileSize then
                  engine.isPaused = true
                else
                  gameClick(engine, mouseX, mouseY)
              else
                if engine.hasWon then
                  currentState = Won
                else if !engine.player.isAlive then
                  currentState = Lost
            )

          case Lost =>
            currentEngine.foreach( engine =>
              handleLoseMenu(engine, mouseX, mouseY)
            )

          case Won =>
            currentEngine.foreach( engine =>
              handleWinMenu(engine, mouseX, mouseY)
            )
          case _ => ()
      }

    def handleLevelSelect(mouseX: Double, mouseY: Double, levels: Array[Level]) =
      levels.find( level =>
        mouseX >= level.x && mouseX <= level.x + level.thumbnailWidth &&
          mouseY >= level.y && mouseY <= level.y + level.thumbnailHeight
      )

    def openDifficultySelect(mouseX: Double, mouseY: Double, selectedLevel: Option[Level]) =
      val panelX = Config.centerX - Config.panelW / 2
      val panelY = Config.centerY - Config.panelH / 2

      if mouseX >= panelX && mouseX <= panelX + Config.panelW &&
        mouseY >= panelY && mouseY <= panelY + Config.panelH then
        selectedLevel.foreach( level =>
          val normalX = Config.centerX - Config.easyLabelW / 2
          val normalY = Config.centerY - Config.easyLabelH / 2 - 130 + Config.labelSpacing * 1.5
          val hardX = Config.centerX - Config.hardLabelW / 2
          val hardY = normalY + Config.labelSpacing

          if mouseX >= normalX && mouseX <= normalX + Config.easyLabelW &&
            mouseY >= normalY && mouseY <= normalY + Config.easyLabelH then
            currentLevel = Some((level, 1.0))
            startLevel(level, 1.0)
          else if mouseX >= hardX && mouseX <= hardX + Config.hardLabelW &&
            mouseY >= hardY && mouseY <= hardY + Config.hardLabelH then
            currentLevel = Some((level, Config.hardDifficultyMult))
            startLevel(level, Config.hardDifficultyMult)
        )
      else
        currentState = GameState.LevelSelect

    def handlePauseMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      val panelX = Config.centerX - Config.panelW / 2
      val panelY = Config.centerY - Config.panelH / 2

      if mouseX >= panelX && mouseX <= panelX + Config.panelW &&
        mouseY >= panelY && mouseY <= panelY + Config.panelH then
        val resumeX = Config.centerX - Config.resumeLabelW / 2
        val resumeY = Config.centerY - (Config.resumeLabelH / 2) - 130 + Config.labelSpacing * 1.5
        val restartX = Config.centerX - Config.restartLabelW / 2
        val restartY = resumeY + Config.labelSpacing
        val quitX = Config.centerX - Config.quitLabelW / 2
        val quitY = restartY + Config.labelSpacing

        if mouseX >= resumeX && mouseX <= resumeX + Config.resumeLabelW &&
           mouseY >= resumeY && mouseY <= resumeY + Config.resumeLabelH then
          engine.isPaused = false
        else if mouseX >= restartX && mouseX <= restartX + Config.restartLabelW &&
                mouseY >= restartY && mouseY <= restartY + Config.restartLabelH then
          currentLevel.foreach( (lvl, diff) => startLevel(lvl, diff))
        else if mouseX >= quitX && mouseX <= quitX + Config.quitLabelW &&
                mouseY >= quitY && mouseY <= quitY + Config.quitLabelH then
          currentState = LevelSelect
          currentEngine = None
      else
        engine.isPaused = false

    def handleBuildMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      if buildMenu.isOpen then
        val panelX = buildMenu.x + tileSize / 2 - Config.buildMenuPanelW / 2
        val panelY = buildMenu.y + tileSize / 2 - Config.buildMenuPanelH / 2

          val insideMenu: Boolean =
            mouseX >= panelX && mouseX <= panelX + Config.buildMenuPanelW &&
              mouseY >= panelY && mouseY <= panelY + Config.buildMenuPanelH

          if insideMenu then
            val firstButtonX = panelX + 4 * buildMenu.padding
            val clickedIndex = ((mouseX - firstButtonX) / (buildMenu.buttonSize + buildMenu.padding)).toInt

            if clickedIndex >= 0 && clickedIndex < buildMenu.towerOptions.size then
              val selectedTower = buildMenu.towerOptions(clickedIndex)

              if engine.player.money >= selectedTower.cost then
                buildMenu.activeTile.foreach( tile =>
                  val centerX = tile.col * Config.tileSize + Config.tileSize / 2.0
                  val centerY = tile.row * Config.tileSize + Config.tileSize / 2.0

                  val newTower = selectedTower match
                    case TowerType.SprinkleGun => new SprinkleGun(centerX, centerY, tile.col, tile.row)
                    case TowerType.PipingBag   => new PipingBag(centerX, centerY, tile.col, tile.row)
                    case TowerType.RollingPin  => new RollingPin(centerX, centerY, tile.col, tile.row, engine)
                    case TowerType.FlourMortar => new FlourMortar(centerX, centerY, tile.col, tile.row, engine)
                    case TowerType.EggTimer    => new EggTimer(centerX, centerY, tile.col, tile.row, engine)

                  engine.towers += newTower
                  tile.placeTower(newTower)
                  engine.player.spendMoney(newTower.cost)
                )
          buildMenu.close()

    def handleTowerMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      if towerMenu.isOpen then
        val panelW = Config.towerMenu1PanelW
        val panelH = Config.towerMenu1PanelH
        val panelX = towerMenu.x + Config.tileSize / 2 - panelW / 2
        val panelY = towerMenu.y + Config.tileSize / 2 - panelH / 2

          val insideMenu: Boolean =
            mouseX >= panelX && mouseX <= panelX + panelW &&
            mouseY >= panelY && mouseY <= panelY + panelH

          if insideMenu then
            towerMenu.activeTower.foreach( tower =>
              val isLeft = mouseX < panelX + panelW / 2

              tower match
                case eggTimer: EggTimer =>
                  if isLeft then
                    eggTimer.activate(engine)
                  else
                    eggTimer.sell(engine)

                case normTower =>
                  if isLeft && towerMenu.upgradeAvail then
                    val currentUpgradeCost = tower.upgradeCost

                    if engine.player.money >= currentUpgradeCost then
                      tower.upgrade()
                      engine.player.spendMoney(currentUpgradeCost)
                  else
                    normTower.sell(engine)
            )

          towerMenu.close()

    def handleWinMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      val panelX = Config.centerX - Config.panelW / 2
      val panelY = Config.centerY - Config.panelH / 2

      if mouseX >= panelX && mouseX <= panelX + Config.panelW &&
        mouseY >= panelY && mouseY <= panelY + Config.panelH then
        val levelsX = Config.centerX - Config.levelsLabelW / 2
        val levelsY = Config.centerY - (Config.levelsLabelH / 2) - 130 + Config.labelSpacing * 3.5

        if mouseX >= levelsX && mouseX <= levelsX + Config.levelsLabelW &&
           mouseY >= levelsY && mouseY <= levelsY + Config.levelsLabelH then
          currentState = LevelSelect
          currentEngine = None

    def handleLoseMenu(engine: GameEngine, mouseX: Double, mouseY: Double) =
      val panelX = Config.centerX - Config.panelW / 2
      val panelY = Config.centerY - Config.panelH / 2

      if mouseX >= panelX && mouseX <= panelX + Config.panelW &&
        mouseY >= panelY && mouseY <= panelY + Config.panelH then
          val restartX = Config.centerX - Config.restartLabelW / 2
          val restartY = Config.centerY - (Config.restartLabelH / 2) - 130 + Config.labelSpacing * 1.5
          val levelsX = Config.centerX - Config.levelsLabelW / 2
          val levelsY = restartY + Config.labelSpacing

          if mouseX >= restartX && mouseX <= restartX + Config.restartLabelW &&
             mouseY >= restartY && mouseY <= restartY + Config.restartLabelH then
            currentLevel.foreach( (lvl, diff) => startLevel(lvl, diff))
          else if mouseX >= levelsX && mouseX <= levelsX + Config.levelsLabelW &&
                  mouseY >= levelsY && mouseY <= levelsY + Config.levelsLabelH then
            currentState = LevelSelect
            currentEngine = None

    // Handles in-game clicks
    def gameClick(engine: GameEngine, mouseX: Double, mouseY: Double) =
      if engine.isPaused then
        handlePauseMenu(engine, mouseX, mouseY)
      else if buildMenu.isOpen then
        handleBuildMenu(engine, mouseX, mouseY)
      else if towerMenu.isOpen then
        handleTowerMenu(engine, mouseX, mouseY)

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
        if currentState == Playing then
          if !engine.isPaused then
            engine.update()

          if engine.hasWon then
            if !resultSaved then
              handleWin()
              resultSaved = true
            currentState = Won

          if !engine.player.isAlive then
            currentState = Lost
        )

      renderer.render(currentState, currentEngine, buildMenu, towerMenu, levels)
    )
    timer.start()

end Main