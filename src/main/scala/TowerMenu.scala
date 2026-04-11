class TowerMenu:
  var isOpen: Boolean = false
  var centerX: Double = 0
  var centerY: Double = 0
  var activeTower: Option[Tower] = None
  val padding = 10
  var openAbove: Boolean = true

  val buttonSize: Double = 60

  def upgradeAvail = activeTower.forall( _.level < 3 )

  def totalWidth =
    val isEggTimer = activeTower.exists( _.isInstanceOf[EggTimer] )
    val multiplier = if upgradeAvail || isEggTimer then 2 else 1

    multiplier * ((buttonSize + padding) + padding)

  def x: Double = centerX - (totalWidth / 2)

  def y: Double =
    val height = buttonSize + padding * 2
    val yOffset = Config.tileSize / 1.5
    if openAbove then centerY - height - yOffset
    else centerY + yOffset

  def open(tower: Tower, openAbove: Boolean) =
    this.centerX = tower.x
    this.centerY = tower.y
    this.openAbove = openAbove
    this.activeTower = Some(tower)
    this.isOpen = true

  def close() =
    isOpen = false
    activeTower = None