import TowerType.{SprinkleGun, PipingBag}

class BuildMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var activeTile: Option[Tile] = None
  val padding = 10

  val buttonSize: Double = 60
  
  val menuHeight: Double = 30

  val towerOptions: List[TowerType] = List(SprinkleGun, PipingBag)

  def open(x: Double, y: Double, tile: Tile) =
    this.x = x
    this.y = y - 60
    this.activeTile = Some(tile)
    this.isOpen = true

  def close() =
    isOpen = false
    activeTile = None

