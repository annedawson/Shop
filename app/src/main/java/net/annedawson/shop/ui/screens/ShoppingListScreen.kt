package net.annedawson.shop.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import net.annedawson.shop.data.ShoppingItem
import net.annedawson.shop.data.Store
import net.annedawson.shop.ui.theme.HighContrastTeal
import net.annedawson.shop.ui.viewmodels.ShoppingViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(viewModel: ShoppingViewModel = viewModel()) {
    val items by viewModel.items.collectAsState()
    val stores by viewModel.stores.collectAsState()
    val selectedStoreId by viewModel.selectedStoreId.collectAsState()

    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        viewModel.moveItem(from.index, to.index)
    }
    
    var showAddItemDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    var showAddStoreDialog by remember { mutableStateOf(false) }
    var showManageStoresDialog by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }
    var newItemQuantity by remember { mutableStateOf("1") }
    var selectedStore by remember { mutableStateOf<Store?>(null) }
    var newStoreName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp),
                            tint = HighContrastTeal
                        )
                        Text("Big Shop") // change for
                        // GitHub test on new T16 laptop
                    }
                },
                actions = {
                    IconButton(onClick = { showManageStoresDialog = true }) {
                        Icon(Icons.Default.Store, contentDescription = "Manage Stores")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                selectedStore = stores.find { it.id == selectedStoreId }
                showAddItemDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (stores.isNotEmpty() || items.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (stores.isNotEmpty() || selectedStoreId != null) {
                        item {
                            FilterChip(
                                selected = selectedStoreId == null,
                                onClick = { viewModel.setStoreFilter(null) },
                                label = { Text("All") }
                            )
                        }
                    }
                    items(stores) { store ->
                        FilterChip(
                            selected = selectedStoreId == store.id,
                            onClick = { viewModel.setStoreFilter(store.id) },
                            label = { Text(store.name) }
                        )
                    }
                }
            }

            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    if (selectedStoreId != null) {
                        ReorderableItem(reorderableLazyListState, key = item.id) { isDragging ->
                            val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp)
                            val interactionSource = remember { MutableInteractionSource() }

                            ShoppingListItem(
                                item = item,
                                storeName = stores.find { it.id == item.storeId }?.name ?: "Unknown",
                                onCheckedChange = { isChecked ->
                                    viewModel.toggleItemChecked(item, isChecked)
                                },
                                onDelete = {
                                    viewModel.deleteItem(item)
                                },
                                onClick = {
                                    editingItem = item
                                    newItemName = item.name
                                    newItemQuantity = item.quantity.toString()
                                    selectedStore = stores.find { it.id == item.storeId }
                                    showAddItemDialog = true
                                },
                                modifier = Modifier
                                    .shadow(elevation)
                                    .longPressDraggableHandle(interactionSource = interactionSource)
                            )
                        }
                    } else {
                        ShoppingListItem(
                            item = item,
                            storeName = stores.find { it.id == item.storeId }?.name ?: "Unknown",
                            onCheckedChange = { isChecked ->
                                viewModel.toggleItemChecked(item, isChecked)
                            },
                            onDelete = {
                                viewModel.deleteItem(item)
                            },
                            onClick = {
                                editingItem = item
                                newItemName = item.name
                                newItemQuantity = item.quantity.toString()
                                selectedStore = stores.find { it.id == item.storeId }
                                showAddItemDialog = true
                            }
                        )
                    }
                }
            }
    }

    if (showManageStoresDialog) {
            AlertDialog(
                onDismissRequest = { showManageStoresDialog = false },
                title = { Text("Manage Stores") },
                text = {
                    LazyColumn {
                        items(stores) { store ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(store.name)
                                IconButton(onClick = { viewModel.deleteStore(store) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Store")
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { showAddStoreDialog = true },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text("Add New Store")
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showManageStoresDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }

        if (showAddStoreDialog) {
            AlertDialog(
                onDismissRequest = { showAddStoreDialog = false },
                title = { Text("Add Store") },
                text = {
                    TextField(
                        value = newStoreName,
                        onValueChange = { newStoreName = it },
                        label = { Text("Store Name") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newStoreName.isNotBlank()) {
                            viewModel.addStore(newStoreName)
                            newStoreName = ""
                            showAddStoreDialog = false
                        }
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddStoreDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showAddItemDialog) {
            AlertDialog(
                onDismissRequest = { 
                    showAddItemDialog = false
                    editingItem = null
                    newItemName = ""
                    newItemQuantity = "1"
                },
                title = { Text(if (editingItem == null) "Add Shopping Item" else "Edit Shopping Item") },
                text = {
                    Column {
                        TextField(
                            value = newItemName,
                            onValueChange = { newItemName = it },
                            label = { Text("Item Name") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = newItemQuantity,
                            onValueChange = { newItemQuantity = it },
                            label = { Text("Quantity") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (stores.isEmpty()) {
                            Text("Please add a store first!", color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Select Store:")
                            stores.forEach { store ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = store == selectedStore || (selectedStore == null && stores.first() == store),
                                        onClick = { selectedStore = store }
                                    )
                                    Text(store.name, modifier = Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = newItemName.isNotBlank() && stores.isNotEmpty(),
                        onClick = {
                            val storeId = selectedStore?.id ?: stores.first().id
                            if (editingItem == null) {
                                viewModel.addItem(
                                    name = newItemName,
                                    quantity = newItemQuantity.toIntOrNull() ?: 1,
                                    storeId = storeId
                                )
                            } else {
                                viewModel.updateItem(
                                    item = editingItem!!,
                                    name = newItemName,
                                    quantity = newItemQuantity.toIntOrNull() ?: 1,
                                    storeId = storeId
                                )
                            }
                            newItemName = ""
                            newItemQuantity = "1"
                            showAddItemDialog = false
                            editingItem = null
                        }
                    ) {
                        Text(if (editingItem == null) "Add" else "Update")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        showAddItemDialog = false
                        editingItem = null
                        newItemName = ""
                        newItemQuantity = "1"
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ShoppingListItem(
    item: ShoppingItem,
    storeName: String,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = onCheckedChange
            )
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "Qty: ${item.quantity} | Store: $storeName", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}
