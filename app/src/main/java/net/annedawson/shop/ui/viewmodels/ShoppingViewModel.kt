package net.annedawson.shop.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.annedawson.shop.data.ShoppingItem
import net.annedawson.shop.data.ShopRepository
import net.annedawson.shop.data.Store

class ShoppingViewModel(private val repository: ShopRepository) : ViewModel() {

    private val _selectedStoreId = MutableStateFlow<Long?>(null)
    val selectedStoreId = _selectedStoreId.asStateFlow()

    val items: StateFlow<List<ShoppingItem>> = combine(
        repository.allItems,
        _selectedStoreId
    ) { allItems, storeId ->
        if (storeId == null) {
            allItems.sortedBy { it.name.lowercase() }
        } else {
            allItems.filter { it.storeId == storeId }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = emptyList()
    )

    fun setStoreFilter(storeId: Long?) {
        _selectedStoreId.value = storeId
    }

    val stores: StateFlow<List<Store>> = repository.allStores
        .map { it.sortedBy { store -> store.name.lowercase() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    fun addItem(name: String, quantity: Int, storeId: Long) {
        viewModelScope.launch {
            // Use repository.allItems directly to get global max position, or items.value for filtered
            // Global is better for consistent ordering.
            // For now, let's just use the current items count as a simple heuristic
            repository.insertItem(ShoppingItem(
                name = name,
                quantity = quantity,
                storeId = storeId,
                position = items.value.size
            ))
        }
    }

    fun addStore(name: String) {
        viewModelScope.launch {
            repository.insertStore(Store(name = name))
        }
    }

    fun toggleItemChecked(item: ShoppingItem, isChecked: Boolean) {
        viewModelScope.launch {
            repository.updateItem(item.copy(isChecked = isChecked))
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun updateItem(item: ShoppingItem, name: String, quantity: Int, storeId: Long) {
        viewModelScope.launch {
            repository.updateItem(item.copy(name = name, quantity = quantity, storeId = storeId))
        }
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        val currentItems = items.value.toMutableList()
        if (fromIndex !in currentItems.indices || toIndex !in currentItems.indices) return

        val item = currentItems.removeAt(fromIndex)
        currentItems.add(toIndex, item)

        viewModelScope.launch {
            val updatedItems = currentItems.mapIndexed { index, shoppingItem ->
                shoppingItem.copy(position = index)
            }
            repository.updateItems(updatedItems)
        }
    }

    fun deleteStore(store: Store) {
        viewModelScope.launch {
            repository.deleteStore(store)
        }
    }
}

class ShoppingViewModelFactory(private val repository: ShopRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShoppingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShoppingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
