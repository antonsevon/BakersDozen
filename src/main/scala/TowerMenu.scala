class TowerMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var centerX: Double = 0
  var centerY: Double = 0
  var activeTower: Option[Tower] = None
  val padding = 10

  val buttonSize: Double = 60

  val totalWidth = 2 * (buttonSize + padding) + padding

  def open(tower: Tower, openAbove: Boolean) =
    var yOffset = 0.0
    if openAbove then yOffset = - Config.tileSize - Config.tileSize / 1.5
    else yOffset = Config.tileSize / 1.5

    this.x = tower.x - (totalWidth / 2)
    this.y = tower.y + yOffset
    this.centerX = tower.x
    this.centerY = tower.y
    this.activeTower = Some(tower)
    this.isOpen = true
    
  def callForUpgrade(tower: Tower) = ???

  def close() =
    isOpen = false
    activeTower = None