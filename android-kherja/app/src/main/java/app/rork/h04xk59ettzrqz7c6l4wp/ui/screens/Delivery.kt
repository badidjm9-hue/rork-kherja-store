package app.rork.h04xk59ettzrqz7c6l4wp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.h04xk59ettzrqz7c6l4wp.AppState
import app.rork.h04xk59ettzrqz7c6l4wp.data.DeliveryOrder
import app.rork.h04xk59ettzrqz7c6l4wp.data.GeoPlace
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.ErrorBanner
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.ErrorState
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.EmptyState
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.KJOutlineButton
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.SkeletonList
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.dzd
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.KJButton
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.KJCard
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.OsmMap
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.MapPin
import app.rork.h04xk59ettzrqz7c6l4wp.ui.components.PinKind
import app.rork.h04xk59ettzrqz7c6l4wp.ui.theme.KJ
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryScreen(state: AppState, driver: Boolean) {
    val scope = rememberCoroutineScope()
    val location by state.location.location.collectAsState()
    var pickup by remember { mutableStateOf<GeoPlace?>(null) }
    var destinationQuery by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf<GeoPlace?>(null) }
    var suggestions by remember { mutableStateOf<List<GeoPlace>>(emptyList()) }
    var routeKm by remember { mutableStateOf<Double?>(null) }
    var vehicle by remember { mutableStateOf("moto") }
    var description by remember { mutableStateOf("") }
    var recipient by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var fee by remember { mutableStateOf<Int?>(null) }
    var orders by remember { mutableStateOf<List<DeliveryOrder>>(emptyList()) }
    var openOrders by remember { mutableStateOf<List<DeliveryOrder>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var quoteError by remember { mutableStateOf<String?>(null) }
    var quoteRetry by remember { mutableStateOf(0) }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) state.location.start()
        else error = state.l("location_needed")
    }

    LaunchedEffect(Unit) {
        if (!state.location.hasPermission()) permission.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
        else state.location.start()
    }
    LaunchedEffect(location) {
        val loc = location ?: return@LaunchedEffect
        if (pickup == null) {
            val label = state.geo.reverse(loc.latitude, loc.longitude, state.language) ?: state.l("my_position")
            pickup = GeoPlace(label, loc.latitude, loc.longitude)
        }
    }
    LaunchedEffect(destination, pickup, driver) {
        val p = pickup
        val d = destination
        routeKm = if (!driver && p != null && d != null) runCatching { state.geo.route(p, d) }.getOrNull()?.distanceKm else null
    }
    LaunchedEffect(vehicle, routeKm, quoteRetry) {
        val p = pickup
        val d = destination
        val km = routeKm
        fee = null
        quoteError = null
        if (!driver && p != null && d != null && km != null) {
            runCatching { state.api.quoteDelivery(p, d, km, vehicle).deliveryFee }
                .onSuccess { fee = it }
                .onFailure { quoteError = state.serverError(it) }
        }
    }

    // A failed refresh keeps the last known orders, so an active delivery never vanishes offline.
    suspend fun refresh() {
        runCatching {
            val mine = state.api.myDeliveryOrders()
            val feed = if (driver && state.profile?.isOnline == true) state.api.openDeliveryOrders() else emptyList()
            mine to feed
        }.onSuccess { (mine, feed) ->
            orders = mine
            openOrders = feed
            loading = false
            loadError = null
        }.onFailure { loadError = state.serverError(it) }
    }

    fun act(action: suspend () -> Unit) {
        scope.launch {
            busy = true
            error = null
            info = null
            runCatching { action() }.onFailure { error = state.serverError(it) }
            refresh()
            busy = false
        }
    }

    LaunchedEffect(driver, state.userId) {
        while (true) {
            refresh()
            delay(6000)
        }
    }

    val active = orders.firstOrNull { it.status in if (driver) listOf("accepted", "picked_up") else listOf("open", "accepted", "picked_up") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(KJ.canvasGradient).padding(horizontal = KJ.screenPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text(state.l("delivery_title"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = KJ.ink)
            Text(state.l(if (driver) "delivery_driver_hint" else "delivery_passenger_hint"), fontSize = 13.sp, color = KJ.muted)
            Spacer(Modifier.height(8.dp))
            error?.let { ErrorBanner(it) }
            if (!loading) loadError?.let { ErrorBanner(it, retryLabel = state.l("retry")) { scope.launch { refresh() } } }
            info?.let { Text(it, color = KJ.success, fontWeight = FontWeight.SemiBold) }
        }

        if (!driver && active == null) {
            item {
                KJCard(Modifier.fillMaxWidth(), spacing = 8.dp) {
                    Text(state.l("delivery_pickup"), fontWeight = FontWeight.Bold, color = KJ.ink)
                    Text(pickup?.label ?: state.l("delivery_wait_location"), color = KJ.muted, fontSize = 13.sp)
                    OutlinedTextField(
                        value = destinationQuery, onValueChange = { destinationQuery = it; destination = null; fee = null },
                        modifier = Modifier.fillMaxWidth(), label = { Text(state.l("delivery_destination")) },
                        singleLine = true,
                    )
                    KJOutlineButton(state.l("delivery_search"), enabled = !busy && destinationQuery.trim().length >= 3) {
                        scope.launch {
                            busy = true; error = null
                            runCatching { state.geo.searchOrThrow(destinationQuery.trim(), state.language, pickup) }
                                .onSuccess { suggestions = it; if (it.isEmpty()) error = state.l("delivery_no_results") }
                                .onFailure { suggestions = emptyList(); error = state.serverError(it) }
                            busy = false
                        }
                    }
                    if (busy) CircularProgressIndicator(color = KJ.blue)
                    suggestions.forEach { place ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(KJ.radiusControl)).background(KJ.softBlue)
                                .clickable(onClickLabel = state.l("delivery_select")) { destination = place; destinationQuery = place.label; suggestions = emptyList() }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.LocationOn, null, tint = KJ.blue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(place.label, color = KJ.ink, modifier = Modifier.weight(1f))
                        }
                    }
                    destination?.let { d ->
                        Text("${state.l("delivery_destination")}: ${d.label}", color = KJ.ink, fontWeight = FontWeight.SemiBold)
                        pickup?.let { p ->
                            OsmMap(
                                modifier = Modifier.fillMaxWidth().height(180.dp),
                                pins = listOf(MapPin(p.lat, p.lng, PinKind.Pickup), MapPin(d.lat, d.lng, PinKind.Destination)),
                            )
                        }
                    }
                }
            }
            item {
                KJCard(Modifier.fillMaxWidth(), spacing = 8.dp) {
                    Text(state.l("delivery_package"), fontWeight = FontWeight.Bold, color = KJ.ink)
                    OutlinedTextField(description, { description = it.take(300) }, modifier = Modifier.fillMaxWidth(), label = { Text(state.l("delivery_package_hint")) })
                    OutlinedTextField(recipient, { recipient = it.take(100) }, modifier = Modifier.fillMaxWidth(), label = { Text(state.l("delivery_recipient")) }, singleLine = true)
                    OutlinedTextField(phone, { phone = it.take(20) }, modifier = Modifier.fillMaxWidth(), label = { Text(state.l("delivery_phone")) }, singleLine = true)
                    OutlinedTextField(note, { note = it.take(300) }, modifier = Modifier.fillMaxWidth(), label = { Text(state.l("delivery_note")) })
                }
            }
            item {
                KJCard(Modifier.fillMaxWidth(), spacing = 8.dp) {
                    Text(state.l("delivery_vehicle"), fontWeight = FontWeight.Bold, color = KJ.ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("moto", "car").forEach { v ->
                            FilterChip(
                                selected = vehicle == v, onClick = { vehicle = v }, label = { Text(state.l(v)) },
                                leadingIcon = { Icon(if (v == "moto") Icons.Filled.TwoWheeler else Icons.Filled.DirectionsCar, null, modifier = Modifier.size(18.dp)) },
                            )
                        }
                    }
                    Text(state.l("delivery_cash_only"), color = KJ.muted, fontSize = 13.sp)
                    fee?.let { Text("${state.l("delivery_fee")}: ${dzd(it)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = KJ.blue) }
                    quoteError?.let { ErrorBanner(it, retryLabel = state.l("retry")) { quoteRetry++ } }
                    KJButton(
                        text = state.l("delivery_create"), enabled = !busy && pickup != null && destination != null &&
                            description.trim().length >= 2 && recipient.trim().length >= 2 && phone.filter { it.isDigit() }.length >= 8 && fee != null,
                        loading = busy,
                    ) {
                        scope.launch {
                            busy = true; error = null; info = null
                            try {
                                val p = pickup!!; val d = destination!!; val km = routeKm ?: state.geo.route(p, d).distanceKm
                                state.api.createDeliveryOrder(p, d, km, vehicle, description.trim(), recipient.trim(), phone.trim(), note.trim().ifBlank { null }, state.profile?.city ?: "Alger")
                                info = state.l("delivery_created")
                                destination = null; destinationQuery = ""; suggestions = emptyList()
                                refresh()
                            } catch (e: Exception) { error = state.serverError(e) }
                            busy = false
                        }
                    }
                }
            }
        }

        if (driver && !loading && active == null && openOrders.isEmpty()) {
            item { EmptyState(Icons.Filled.LocalShipping, state.l(if (state.profile?.isOnline == true) "delivery_no_orders" else "go_online_first")) }
        }

        if (driver && active == null) {
            items(openOrders, key = { it.id }) { order ->
                KJCard(Modifier.fillMaxWidth(), spacing = 8.dp) {
                    Text("${order.pickupLabel} → ${order.destLabel}", fontWeight = FontWeight.Bold, color = KJ.ink)
                    Text(order.packageDescription, color = KJ.muted)
                    Text("${order.distanceKm} km · ${dzd(order.deliveryFee)} · ${state.l(order.vehicle)}", color = KJ.blue, fontWeight = FontWeight.Bold)
                    KJButton(state.l("delivery_accept"), enabled = !busy, loading = busy) {
                        act { state.api.claimDeliveryOrder(order.id) }
                    }
                }
            }
        }

        active?.let { order ->
            item {
                KJCard(Modifier.fillMaxWidth(), spacing = 8.dp) {
                    Text(state.l("delivery_active"), fontWeight = FontWeight.Bold, color = KJ.ink)
                    Text("${order.pickupLabel} → ${order.destLabel}", color = KJ.ink)
                    Text(order.packageDescription, color = KJ.muted)
                    Text("${order.recipientName} · ${order.recipientPhone}", color = KJ.ink, fontWeight = FontWeight.SemiBold)
                    Text("${dzd(order.deliveryFee)} · ${state.l("delivery_cash_only")}", color = KJ.blue, fontWeight = FontWeight.Bold)
                    if (driver && order.status == "accepted") {
                        KJButton(state.l("delivery_picked_up"), enabled = !busy, loading = busy) {
                            act { state.api.updateDeliveryStatus(order.id, "picked_up") }
                        }
                    } else if (driver && order.status == "picked_up") {
                        KJButton(state.l("delivery_delivered"), enabled = !busy, loading = busy) {
                            act { state.api.updateDeliveryStatus(order.id, "delivered") }
                        }
                    } else if (!driver && order.status == "open") {
                        KJButton(state.l("delivery_cancel"), enabled = !busy, loading = busy, brush = androidx.compose.ui.graphics.SolidColor(KJ.burgundy)) {
                            act { state.api.cancelDeliveryOrder(order.id) }
                        }
                    }
                    Text(state.l("delivery_status_${order.status}"), color = KJ.muted, fontSize = 13.sp)
                }
            }
        }

        // Cancelled or expired requests stay visible so the outcome is never silent.
        val last = orders.firstOrNull()
        if (!driver && active == null && last != null && last.status in listOf("cancelled", "expired")) {
            item {
                KJCard(Modifier.fillMaxWidth()) {
                    Text(state.l("delivery_last"), color = KJ.muted, fontSize = 13.sp)
                    Text(state.l("delivery_status_${last.status}"), color = KJ.danger, fontWeight = FontWeight.Bold)
                    Text("${last.pickupLabel} → ${last.destLabel}", color = KJ.ink)
                }
            }
        }
        if (!loading && orders.isEmpty() && !driver) {
            item { EmptyState(Icons.Filled.LocalShipping, state.l("delivery_empty")) }
        }
        if (loading) item {
            val failure = loadError
            if (failure == null) SkeletonList(3)
            else ErrorState(state.l("load_failed"), failure, state.l("retry")) { loadError = null; scope.launch { refresh() } }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
