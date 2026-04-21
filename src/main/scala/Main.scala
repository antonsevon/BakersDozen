package bakersdozen

import engine.{GameWorld, InputHandler, Renderer}
import ui.{BuildMenu, TowerMenu}
import utilities.Config.aspectRatio
import utilities.GameState.{Lost, Playing, Won}
import utilities.{Achievement, Config, GameState, Level, Save, level1Thumbnail, level2Thumbnail, level3Thumbnail}
import scalafx.animation.AnimationTimer
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.layout.BorderPane

object Main extends JFXApp3:
  
  var currentState = GameState.LevelSelect
  var currentEngine: Option[GameWorld] = None
  var currentLevel: Option[(Level, Double)] = None

  lazy val buildMenu = BuildMenu()
  lazy val towerMenu = TowerMenu()
  lazy val renderer = new Renderer(Config.defaultWidth, Config.defaultHeight)

  private var resultSaved = false

  lazy val levels = Array(
    Level(1, "Doughnut Domain", "level1.json", 400, level1Thumbnail),
    Level(2, "Croissant Canyon", "level2.json", 300, level2Thumbnail),
    Level(3, "Ice Cream Island", "level3.json", 300, level3Thumbnail)
  )

  // Starts the level
  def startLevel(level: Level, difficulty: Double) =
    resultSaved = false
    val engine = new GameWorld(level)

    engine.difficultyMult = difficulty
    currentEngine = Some(engine)
    currentState = GameState.Playing

  def start() =
    var resizing = false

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


    // Listener for window resizing width.
    // Created with the help of AI
    stage.widthProperty().addListener( (_, _, newWidth) =>
      if !resizing then
        resizing = true
        val targetHeight = newWidth.doubleValue() / aspectRatio

        if Math.abs(stage.getHeight - targetHeight) > 1.0 then
          stage.setHeight(targetHeight)

        resizing = false
    )

    // Listener for window resizing height
    // Created with the help of AI
    stage.heightProperty().addListener( (_, _, newHeight) =>
      if !resizing then
        resizing = true
        val targetWidth = newHeight.doubleValue() * aspectRatio

        if Math.abs(stage.getWidth - targetWidth) > 1.0 then
          stage.setWidth(targetWidth)

        resizing = false
    )

    val input = new InputHandler()
    input.initialize()

    // Loads a level and sets the current engine and state
    def loadLevel(level: Level) =
      currentEngine = Some(new GameWorld(level))
      currentState = GameState.Playing

    // Handles the player winning the level
    def handleWin() =
      currentEngine.foreach( engine =>
        val levelID = engine.level.id
        val gotNormalWin = engine.difficultyMult >= 1
        val gotHardWin = engine.difficultyMult >= Config.hardDifficultyMult
        val gotNoSales = !engine.towerSold
        val gotNoDamage = engine.player.HP == 10

        val currentSave = Save.load()

        val existingAchievement = currentSave.levels.getOrElse(levelID, Achievement())
        val updated = Achievement(
          existingAchievement.normalWin || gotNormalWin,
          existingAchievement.hardWin || gotHardWin,
          existingAchievement.noSales || gotNoSales,
          existingAchievement.noDamage || gotNoDamage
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