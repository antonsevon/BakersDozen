package entities.towers

import engine.GameWorld
import entities.Enemy
import entities.projectiles.{Projectile, Sprinkle}
import entities.towers.TowerType.EggTimer
import utilities.*

class EggTimer(x: Double, y: Double, col: Int, row: Int, engine: GameWorld) extends Tower(x, y, col, row, EggTimer):
  val boostTime = 15 * 60
  var animationTimer = 0
  
  currentFrames = Seq(eggTimer1, eggTimer2, eggTimer3, eggTimer4)
  fireRate = -1

  // Defines the animation speed
  override def animationSpeed: Double = Config.animationSpeed

  override def newProjectile(target: Enemy, engine: GameWorld): Option[Projectile] = None

  // Applies the boost to all built towers on the map
  override def shoot(engine: GameWorld): Unit =
    engine.towers.foreach( tower =>
      if tower.towerType != EggTimer then tower.boostTimer = boostTime
    )
    animationTimer = boostTime

  // Updates the animaiton
  override def updateAnimation(): Unit =
    if animationTimer > 0 then
      frameClock += 1
      if frameClock >= animationSpeed then
        frameClock = 0
        if currentAnimFrame < 1 || currentAnimFrame >= 3 then
          currentAnimFrame = 1
        else
          currentAnimFrame += 1
    else
      currentAnimFrame = 0
      frameClock = 0

  // Updates the state
  override def update(engine: GameWorld): Unit =
    if reloadTime > 0 then
      reloadTime -= 1

    if animationTimer > 0 then 
      animationTimer -= 1

    updateAnimation()

    activeProjectiles.clear()

  // Activates the boost
  def activate(engine: GameWorld) =
    if reloadTime <= 0 then
      shoot(engine)
      reloadTime = fireRate
