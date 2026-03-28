import TowerType.{SprinkleGun, TestTower}

class BuildMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var activeTile: Option[Tile] = None
  val padding = 2

  val buttonSize: Double = 40
  val menuWidth: Double = 100
  val menuHeight: Double = 50

  val towerOptions: List[TowerType] = List(SprinkleGun, TestTower)

  def open(x: Double, y: Double, tile: Tile) =
    this.x = x
    this.y = y - 60
    this.activeTile = Some(tile)
    this.isOpen = true

  def close() =
    isOpen = false
    activeTile = None

