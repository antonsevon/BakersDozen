import TowerType.{EggTimer, FlourMortar, PipingBag, RollingPin, SprinkleGun}

class BuildMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var activeTile: Option[Tile] = None
  val padding = 10

  val buttonSize: Double = 60

  val towerOptions: List[TowerType] = List(SprinkleGun, PipingBag, RollingPin, FlourMortar, EggTimer)

  def totalWidth =
    towerOptions.size * (buttonSize + padding) + padding

  def open(tile: Tile, openAbove: Boolean) =
    var yOffset = 0.0
    if openAbove then yOffset = - Config.tileSize - Config.tileSize / 1.5
    else yOffset = Config.tileSize / 1.5

    val tileCenterX = tile.col * Config.tileSize + Config.tileSize / 2
    val tileCenterY = tile.row * Config.tileSize + Config.tileSize / 2
    this.x = tileCenterX - (this.totalWidth / 2)
    this.y = tileCenterY + yOffset
    this.activeTile = Some(tile)
    this.isOpen = true

  def close() =
    isOpen = false
    activeTile = None

