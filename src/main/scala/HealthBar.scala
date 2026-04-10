import scalafx.scene.paint.Color

class HealthBar(host: Enemy):
  val width: Double = Config.tileSize / 1.4
  val height: Double = Config.tileSize / 8
  val arc: Double = Config.tileSize / 10
  val padding: Double = Config.tileSize / 12
  val bgOffsetX: Double = (Config.tileSize - width) / 2

  val maxHP: Double = currentHP

  def currentHP: Double =
    host match
      case enemy: Enemy => enemy.getHP
      case _ => 0.0

  def ratio: Double = currentHP / maxHP

  def newWidth(): Double =
    val potWidth = width * ratio - padding
    if potWidth > padding then
      width * ratio - padding
    else potWidth + padding

