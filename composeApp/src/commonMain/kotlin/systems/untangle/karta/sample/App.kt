package systems.untangle.karta.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import systems.untangle.karta.Karta
import systems.untangle.karta.base.LocalConverter
import systems.untangle.karta.base.LocalCursor
import systems.untangle.karta.base.LocalViewingBoundingBox
import systems.untangle.karta.base.LocalZoom
import systems.untangle.karta.composables.*
import systems.untangle.karta.conversion.latitudeDMS
import systems.untangle.karta.conversion.longitudeDMS
import systems.untangle.karta.data.*
import systems.untangle.karta.network.TileServer
import systems.untangle.karta.popup.Popup
import systems.untangle.karta.popup.PopupItem
import systems.untangle.karta.popup.rememberPopupContext
import systems.untangle.karta.selection.ItemSelectionState
import systems.untangle.karta.selection.SelectionItem
import systems.untangle.karta.selection.rememberSelectionContext

val redPin = Res.drawable.redPin
val bluePin = Res.drawable.bluePin
val greenPin = Res.drawable.greenPin

fun choosePinResource(itemState: ItemSelectionState): DrawableResource {
    return if (itemState.selected) greenPin
        else if (itemState.hovered) bluePin
        else redPin
}

val darkBlue = Color(0xFF00008B)
val lightBlue = Color(0xFFA0A0FF)
val lightGray = Color(0xFFA0A0A0)

val home = Coordinates(-20.296099, -40.348038)
val cefet = Coordinates(-20.310563, -40.318772)
val ilhaBoi = Coordinates(-20.310662, -40.2815008)

val rota = listOf(
    Coordinates(-20.311070, -40.302298),
    Coordinates(-20.307223, -40.302819),
    Coordinates(-20.301494, -40.298605),
    Coordinates(-20.287535, -40.304205)
)

val aeroporto = listOf(
    Coordinates(-20.265507, -40.296735),
    Coordinates(-20.272795, -40.284709),
    Coordinates(-20.271891, -40.283167),
    Coordinates(-20.273302, -40.280667),
    Coordinates(-20.269135, -40.274689),
    Coordinates(-20.244144, -40.278206),
    Coordinates(-20.242743, -40.280783)
)


data class TileServerOption(
    val name: String,
    val server: TileServer
)

val humanitaire = TileServerOption("Humanitaire", TileServer("https://a.tile.openstreetmap.fr/hot/{zoom}/{x}/{y}.png"))
val cyclo = TileServerOption("CyclOSM", TileServer("https://a.tile-cyclosm.openstreetmap.fr/cyclosm/{zoom}/{x}/{y}.png"))

data class PointOfInterest(
    val name: String,
    var coordinates: Coordinates
)


@Composable
fun App() {
    val tileServer = remember { mutableStateOf(humanitaire) }
    val createdPins = remember { mutableStateListOf<PointOfInterest>() }
    val movableCreatedPins = remember { mutableStateListOf<PointOfInterest>() }
    val createdCircles = remember { mutableStateListOf<PointOfInterest>() }

    val selectionContext = rememberSelectionContext()
    val popupContext = rememberPopupContext()

    val options = remember(createdPins) {
        listOf(
            PopupItem("Create new Pin") { coords ->
                val pinName = "PIN${createdPins.size + movableCreatedPins.size}"
                val poi = PointOfInterest(pinName, coords)
                createdPins.add(poi)
            },

            PopupItem("Create new Circle") { coords ->
                val pinName = "CIRCLE${createdCircles.size}"
                val poi = PointOfInterest(pinName, coords)
                createdCircles.add(poi)
            },

            PopupItem("Start new Polyline") { println("LILI") }
        )
    }

    Karta(
        tileServer = tileServer.value.server,
        initialCoords = home,
        initialZoom = 14,

        onMapDragged = {
            popupContext.hide()
        },

        onPress = {
            selectionContext.clearSelection()
            popupContext.hide()
        },

        onLongPress = { pointerPosition ->
            val coordinates = pointerPosition.coordinates
            popupContext.show(
                coordinates,
                options)
        }
    ) {
        val cursor = LocalCursor.current
        val viewingRegion = LocalViewingBoundingBox.current
        val converter = LocalConverter.current
        val zoom = LocalZoom.current

        var homeCoords by remember { mutableStateOf(home) }
        val cefetCoords by remember { mutableStateOf(cefet) }

        val aeroportCoords = remember {
            mutableStateListOf <Coordinates> ().apply {
                addAll(aeroporto)
            }
        }

        SelectionItem(
            selectionContext = selectionContext,
            itemId = "home"
        ) { itemState ->
            for (k in 1..3) {
                Circle(
                    coords = homeCoords,
                    radius = k * 500f,
                    radiusUnit = DistanceUnit.METERS,
                    borderWidth = 2f,
                    fillColor = null
                )
            }

            MovableMarker(
                coords = homeCoords,
                coordsSetter = { coords -> homeCoords = coords},
                itemSelectionState = itemState,
                anchoring = DoubleOffset(0.5, 1.0)
            ) {
				Sprite(
					resource = choosePinResource(itemState),
                    dimensions = PxSize(30.px, 48.px)
				)
			}
        }

        SelectionItem(
            selectionContext = selectionContext,
            itemId = "cefet"
        ) { itemState ->
             Marker(
                coords = cefetCoords,
                itemSelectionState = itemState,
                anchoring = DoubleOffset(0.5, 1.0)
            ) {
                Sprite(
                    resource = choosePinResource(itemState),
                    dimensions = PxSize(30.px, 48.px)
                )
             }
        }

        createdPins.forEach { poi ->
            SelectionItem(
                selectionContext = selectionContext,
                itemId = poi.name
            ) { itemState ->
                Marker(
                    coords = poi.coordinates,
                    itemSelectionState = itemState,
                    anchoring = DoubleOffset(0.5, 1.0),
                    onLongPress = {
                        popupContext.show(
                            poi.coordinates,
                            listOf (
                                PopupItem("Remove Pin") {
                                    createdPins.remove(poi)
                                },

                                PopupItem("Unlock Pin") {
                                    movableCreatedPins.add(poi)
                                    createdPins.remove(poi)
                                }
                            ))
                    }
                ) {
                   Sprite(
                       resource = choosePinResource(itemState),
                       dimensions = PxSize(30.px, 48.px),
                   )
                }
            }
        }

        movableCreatedPins.forEach { poi ->
            SelectionItem(
                selectionContext = selectionContext,
                itemId = poi.name
            ) { itemState ->
                MovableMarker(
                    coords = poi.coordinates,
                    coordsSetter = { coords -> poi.coordinates = coords },
                    itemSelectionState = itemState,
                    anchoring = DoubleOffset(0.5, 1.0),

                    onLongPress = {
                        popupContext.show(
                            poi.coordinates,
                            listOf (
                                PopupItem("Remove Pin") {
                                    movableCreatedPins.remove(poi)
                                },

                                PopupItem("Lock Pin") {
                                    createdPins.add(poi)
                                    movableCreatedPins.remove(poi)
                                }
                            ))
                    }
                ) {
                    Sprite(
                        resource = choosePinResource(itemState),
                        dimensions = PxSize(30.px, 48.px)
                    )
                }
            }
        }

        createdCircles.forEach { poi ->
            SelectionItem(
                selectionContext = selectionContext,
                itemId = poi.name
            ) { itemState ->
                Circle(
                    coords = poi.coordinates,
                    radius = 10f,
                    borderWidth = 1f,
                    fillColor = if (itemState.selected) Color.Green else Color.Blue
                )
            }
        }

        Marker(
            coords = ilhaBoi
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Sprite(
                    resource = redPin,
                    dimensions = PxSize(30.px, 48.px)
                )

                Box {
                    Text(
                        text = "Ilha do Boi",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { hideFromAccessibility() }
                            .shadow(elevation = 8.dp, shape = RectangleShape),
                        style = TextStyle(
                            shadow = null,
                            drawStyle = Stroke(1.5f)
                        )
                    )

                    Text(
                        text = "Ilha do Boi",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Polyline(
            coordsList = rota,
            strokeColor = Color.Blue,
            strokeWidth = 5.0f
        )

        EditablePolyline(
            coordsList = aeroportCoords.toList(),
            coordsSetter = { index, value -> aeroportCoords[index] = value },
            strokeColor = Color.Black,
            fillColor = Color.Green,
            fillAlpha = 0.6f,
            closed = true
        )

        if (popupContext.hasContents) {
            Popup(popupContext)
        }

        /*Column {
            Text("${cursor.latitude}")
            Text("${cursor.longitude}")
            Text("${viewingRegion.topLeft}")
            Text("${viewingRegion.bottomRight}")
            Text("${converter.convertToOffset(cursor)}")
            Text("Zoom = $zoom")

        }*/

        if (null != cursor) {
            Box(
                modifier = Modifier.fillMaxSize().padding(5.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                        .shadow(elevation = 30.dp, shape = RoundedCornerShape(8.dp))
                        .background(Color.LightGray)
                        .padding(8.dp),

                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(latitudeDMS(cursor.latitude))
                    Text(longitudeDMS(cursor.longitude))
                }
            }
        }

        Box (
            modifier = Modifier.fillMaxSize().padding(5.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column (
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                    .shadow(elevation = 30.dp, shape = RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
                    .padding(5.dp)
            ) {
                Button(
                    onClick = { zoom.increment() },
                    modifier = Modifier.size(25.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = darkBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("+")
                }

                // how to properly rotate a container
                // https://stackoverflow.com/a/71129399

                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .graphicsLayer {
                            rotationZ = 270f
                            transformOrigin = TransformOrigin(0f, 0f)
                        }
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(
                                Constraints(
                                    minWidth = constraints.minHeight,
                                    maxWidth = constraints.maxHeight,
                                    minHeight = constraints.minWidth,
                                    maxHeight = constraints.maxHeight,
                                )
                            )
                            layout(placeable.height, placeable.width) {
                                placeable.place(-placeable.width, 0)
                            }
                        }
                        .width(150.dp)
                        .height(25.dp)
                ) {
                    Slider(
                        value = zoom.level.toFloat(),
                        onValueChange = { },
                        valueRange = 2.0f..19.0f,
                        steps = 18,
                        colors = SliderDefaults.colors(
                            activeTickColor = darkBlue,
                            activeTrackColor = darkBlue,
                            inactiveTickColor = lightBlue,
                            inactiveTrackColor = lightBlue,
                            thumbColor = darkBlue
                        )
                    )
                }

                Button(
                    onClick = { zoom.decrement() },
                    modifier = Modifier.size(25.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = darkBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("-")
                }
            }
        }

        Box (
            modifier = Modifier.fillMaxSize().padding(5.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Button(
                    modifier = Modifier
                        .width(100.dp)
                        .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                        .height(35.dp),

                    onClick = { tileServer.value = humanitaire },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (tileServer.value == humanitaire) darkBlue else lightGray,
                        contentColor = Color.White
                    )
                ) {
                    Text("Humanitaire")
                }

                Button(
                    modifier = Modifier
                        .width(100.dp)
                        .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                        .height(35.dp),

                    onClick = { tileServer.value = cyclo },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (tileServer.value == cyclo) darkBlue else lightGray,
                        contentColor = Color.White
                    )
                ) {
                    Text("Cyclo")
                }
            }
        }
    }
}
