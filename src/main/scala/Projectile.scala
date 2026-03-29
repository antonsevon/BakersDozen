import scala.math.hypot

class Projectile(var x: Double, var y: Double, tower: Tower, target: Enemy | Tile):

  val speed: Double = tower.projSpeed
  var atGoal = false

  // Returns the target's location as (x, y)
  def getXY(): (Double, Double) =
    target match
      case enemy: Enemy => (enemy.x, enemy.y)
      case obstacle: Tile => (obstacle.worldPos()._1, obstacle.worldPos()._2)

  def getDistanceXY(): (Double, Double) =
    val (targetX, targetY) = getXY()
    val distX = targetX - x
    val distY = targetY - y

    (distX, distY)


  def getDistance(): Double =
   val distX = getDistanceXY()._1
   val distY = getDistanceXY()._2

    hypot(distX, distY)

  def updateProjectile() =
    val (targetX, targetY) = getXY()
    val (distX, distY) = getDistanceXY()

    if getDistance() < speed then
      x = targetX
      y = targetY
      atGoal = true

      target match
        case enemy: Enemy => enemy.takeDamage(tower.damage)
        case obstacle: Tile => ??? //TODO: Add obstacle damage

    else
      x += (distX / getDistance()) * speed
      y += (distY / getDistance()) * speed

  def update(): Unit =
    updateProjectile()
