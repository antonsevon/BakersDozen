import TileType.Grass
import scalafx.Includes.*
import scalafx.animation.AnimationTimer
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.input.MouseEvent
import scalafx.scene.layout.Pane
import scalafx.scene.control.*

import scala.collection.mutable.Buffer
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

object Main extends JFXApp3:

  def start() =

    val tileSize = 32

    val buildMenu = BuildMenu()

    val mapManager = new MapManager(tileSize)
    mapManager.loadMap(getClass.getResource("/levels/test.json").getPath)

    // Tower stuff
    var towers = Buffer[Tower]()

    // Projectile stuff
    var projectiles = Buffer[Projectile]()

    // Enemy stuff
    var enemies = Buffer[Enemy]()
    val spawnPos = mapManager.getWaypoints.head
    var spawnedEnemies = 0
    var framesSinceLastSpawn = 0
    val delayFrames = 120 // The amount of delay between spawning, should maybe vary according to wave?
    val enemyCount = mapManager.getEnemyCount

    val renderer = new Renderer(mapManager, tileSize)

    def updateProjectiles() =
      towers.foreach( tower =>
        tower.activeProjectiles.foreach( projectile =>
          projectiles += projectile
        )
      )

    // For spawning enemies
    def spawnEnemies() =
      if spawnedEnemies < enemyCount then
        framesSinceLastSpawn += 1 // Adds one to the counter

        // Spawns the enemies according to the delay set
        if framesSinceLastSpawn == delayFrames then
          enemies += Doughnut(mapManager.getWaypointsWorld)
          spawnedEnemies += 1 // Marks the enmy as spawned
          framesSinceLastSpawn = 0 // Resets the counter

    stage = new JFXApp3.PrimaryStage:
      title = "TowerDefense"
      scene = new Scene(
        renderer.canvas.width.value, renderer.canvas.height.value) {
        content = renderer.canvas

        // Handles mouse clicks
        onMouseClicked = (m: scalafx.scene.input.MouseEvent) => {
          val mouseX = m.getX
          val mouseY = m.getY

          if buildMenu.isOpen then
            if mouseX >= buildMenu.x && mouseX <= buildMenu.x + buildMenu.buttonSize &&
              mouseY >= buildMenu.y && mouseY <= buildMenu.y + buildMenu.buttonSize then

              buildMenu.activeTile.foreach( tile =>
                val centerX = tile.col * tileSize + tileSize / 2.0 // teeppä tähä oma metodi
                val centerY = tile.row * tileSize + tileSize / 2.0
                val newTower = SprinkleGun(centerX, centerY)

                towers += newTower
                tile.placeTower(newTower)
              )
              buildMenu.close()
            else
              buildMenu.close()
          else
            mapManager.getTileAtPixel(mouseX, mouseY).foreach( tile =>
              if tile.tileType == Grass then
                buildMenu.open(mouseX, mouseY, tile)
            )
          }
        }


    // Updates the game 60 times a second
    // Calls on the "update" methods
    val timer = AnimationTimer( _ =>

      spawnEnemies()

      updateProjectiles()

      enemies.foreach( _.update() )
      
      towers.foreach( _.update(enemies.toSeq) )

      enemies = enemies.filter( enemy => enemy.isAlive && !enemy.atGoal )

      // Here to fix a bug where the first two projectiles don't despawn. Fix in post
      projectiles = projectiles.filter( projectile => !projectile.atGoal )

      renderer.render(enemies.toSeq, towers.toSeq, projectiles.toSeq, buildMenu)
    )

    timer.start()

    val root = Pane()

  end start

end Main

