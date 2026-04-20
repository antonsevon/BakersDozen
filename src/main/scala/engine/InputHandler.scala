package engine

import bakersdozen.Main
import bakersdozen.Main.*
import engine.GameWorld
import entities.towers.*
import map.Tile
import map.TileType.Grass
import scalafx.Includes.jfxMouseEvent2sfx
import utilities.*
import utilities.Config.tileSize
import utilities.GameState.*

class InputHandler:

  var selectedLevel: Option[Level] = None

  // Initializes the InputHandler
  def initialize() =
    renderer.canvas.onMouseClicked = (e) => {
      // Sets the target width and height
      val (targetW, targetH) =
        currentState match
          case Playing =>
            currentEngine.map( engine =>
              ( (Config.widthInCol * tileSize), (Config.heightInRow * tileSize) )
            ).getOrElse( (Config.defaultWidth.toDouble, Config.defaultHeight.toDouble) )
          case _ =>
            (Config.defaultWidth.toDouble, Config.defaultHeight.toDouble)

      // Translates the mouse clicks to game coordinates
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
          currentEngine.foreach(handlePlaying(_, mouseX, mouseY))

        case Lost =>
          currentEngine.foreach(handleLoseMenu(_, mouseX, mouseY))

        case Won =>
          currentEngine.foreach(handleWinMenu(_, mouseX, mouseY))

        case _ => ()
    }

  // Handles clicks in Playing state
  def handlePlaying(engine: GameWorld, mouseX: Double, mouseY: Double) =
    if !engine.hasWon && engine.player.isAlive then
      val buttonX = Config.defaultWidth - Config.tileSize * 2

      if !engine.isPaused &&
         mouseX >= buttonX && mouseX <= buttonX + Config.tileSize &&
         mouseY >= 0 && mouseY <= Config.tileSize then
        engine.isPaused = true
        buildMenu.close()
        towerMenu.close()
      else
        gameClick(engine, mouseX, mouseY)
    else
      if engine.hasWon then
        currentState = Won
      else if !engine.player.isAlive then
        currentState = Lost

  // Handles clicks in Level Select state
  def handleLevelSelect(mouseX: Double, mouseY: Double, levels: Array[Level]) =
    levels.find( level =>
      mouseX >= level.x && mouseX <= level.x + level.thumbnailWidth &&
        mouseY >= level.y && mouseY <= level.y + level.thumbnailHeight
    )

  // Handles clicks difficulty menu opening and selection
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
          Main.startLevel(level, 1.0)
        else if mouseX >= hardX && mouseX <= hardX + Config.hardLabelW &&
          mouseY >= hardY && mouseY <= hardY + Config.hardLabelH then
          currentLevel = Some((level, Config.hardDifficultyMult))
          Main.startLevel(level, Config.hardDifficultyMult)
      )
    else
      currentState = LevelSelect

  // Handles clicks in pause menu
  def handlePauseMenu(engine: GameWorld, mouseX: Double, mouseY: Double) =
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
        currentLevel.foreach( (lvl, diff) => Main.startLevel(lvl, diff))
      else if mouseX >= quitX && mouseX <= quitX + Config.quitLabelW &&
              mouseY >= quitY && mouseY <= quitY + Config.quitLabelH then
        currentState = LevelSelect
        currentEngine = None
    else
      engine.isPaused = false

  // Handles clicks in the build menu
  def handleBuildMenu(engine: GameWorld, mouseX: Double, mouseY: Double) =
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

  // Handles clicks in the tower menu
  def handleTowerMenu(engine: GameWorld, mouseX: Double, mouseY: Double) =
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
                else if !isLeft then
                  normTower.sell(engine)
          )

        towerMenu.close()

  // Handles clicks in the win menu
  def handleWinMenu(engine: GameWorld, mouseX: Double, mouseY: Double) =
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

  // Handles clicks in the loss menu
  def handleLoseMenu(engine: GameWorld, mouseX: Double, mouseY: Double) =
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
          currentLevel.foreach( (lvl, diff) => Main.startLevel(lvl, diff))
        else if mouseX >= levelsX && mouseX <= levelsX + Config.levelsLabelW &&
                mouseY >= levelsY && mouseY <= levelsY + Config.levelsLabelH then
          currentState = LevelSelect
          currentEngine = None

  // Handles tower menu opening click. 
  // Calculates, if the menu should be opened above or below.
  def handleTowerClick(tower: Tower, mouseY: Double) =
    val openAbove = mouseY > Config.tileSize * 2

    towerMenu.open(tower, openAbove)

  // Handles buidl menu opening click.
  // Calculates, if the menu should be opened above or below and x-offset.
  def handleBuildClick(tile: Tile, mouseX: Double, mouseY: Double) =
    val openAbove = mouseY > Config.tileSize * 2
    val offsetX = menuOffsetX(mouseX)

    buildMenu.open(tile, openAbove, offsetX)

  // Calculates the x-offset for the buidl menu
  def menuOffsetX(mouseX: Double) =
    if mouseX <= Config.tileSize * 2 then
      Config.tileSize
    else if mouseX >= Config.tileSize * (Config.widthInCol - 2) then
      - Config.tileSize
    else 0

  // Handles clicks on tiles based on the content of that tile.
  def handleTileClick(engine: GameWorld, mouseX: Double, mouseY: Double) =
    engine.mapManager.getTileAtPixel(mouseX, mouseY).foreach( tile =>
        tile.getTower(engine) match
          case Some(tower) =>
            handleTowerClick(tower, mouseY)

          case None if tile.tileType == Grass =>
            handleBuildClick(tile, mouseX, mouseY)

          case _ => ()
      )

  // Handles in-game clicks
  def gameClick(engine: GameWorld, mouseX: Double, mouseY: Double) =
    if engine.isPaused then
      handlePauseMenu(engine, mouseX, mouseY)
    else if buildMenu.isOpen then
      handleBuildMenu(engine, mouseX, mouseY)
    else if towerMenu.isOpen then
      handleTowerMenu(engine, mouseX, mouseY)

    else handleTileClick(engine, mouseX, mouseY)
