class TowerMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var activeTower: Option[Tower] = None
  val padding = 10

  val buttonSize: Double = 60

  val totalWidth = 2 * (buttonSize + padding) + padding

  def open(tower: Tower, openAbove: Boolean) =
    var yOffset = 0.0
    if openAbove then yOffset = - Config.tileSize - Config.tileSize / 1.5
    else yOffset = Config.tileSize / 1.5

    val towerCenterX = tower.x
    val towerCenterY = tower.y
    this.x = towerCenterX - (totalWidth / 2)
    this.y = towerCenterY + yOffset
    this.activeTower = Some(tower)
    this.isOpen = true

  def close() =
    isOpen = false
    activeTower = None