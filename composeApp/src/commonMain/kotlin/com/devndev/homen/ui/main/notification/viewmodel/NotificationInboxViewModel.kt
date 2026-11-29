package com.devndev.homen.ui.main.notification.viewmodel

import androidx.lifecycle.viewModelScope
import com.devndev.homen.core.common.base.BaseViewModel
import com.devndev.homen.core.domain.model.common.ApiResult
import com.devndev.homen.core.domain.model.notification.NotificationCategory
import com.devndev.homen.core.domain.model.notification.NotificationItem
import com.devndev.homen.core.domain.usecase.notification.GetNotificationsUseCase
import com.devndev.homen.core.domain.usecase.notification.ReadNotificationUseCase
import com.devndev.homen.util.DateUtil
import kotlinx.coroutines.launch

class NotificationInboxViewModel(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val readNotificationUseCase: ReadNotificationUseCase
) : BaseViewModel<NotificationInboxContract.Event, NotificationInboxContract.State, NotificationInboxContract.Effect>() {

    override fun setInitialState() = NotificationInboxContract.State()

    override fun handleEvents(event: NotificationInboxContract.Event) {
        when (event) {
            NotificationInboxContract.Event.OnInit -> {
                fetchNotifications(viewState.value.selectedCategory)
            }

            is NotificationInboxContract.Event.OnSelectCategory -> {
                setState {
                    copy(
                        selectedCategory = event.category,
                        isDropdownExpanded = false
                    )
                }
                fetchNotifications(event.category)
            }

            is NotificationInboxContract.Event.OnNotificationClick -> {
                onNotificationClick(event.item)
            }

            NotificationInboxContract.Event.OnToggleFilterDropdown -> {
                setState { copy(isDropdownExpanded = !isDropdownExpanded) }
            }

            NotificationInboxContract.Event.OnDismissFilterDropdown -> {
                setState { copy(isDropdownExpanded = false) }
            }

            NotificationInboxContract.Event.OnBackClick -> {
                setEffect { NotificationInboxContract.Effect.PopBackStack }
            }
        }
    }

    private fun onNotificationClick(item: NotificationItem) {
        viewModelScope.launch {
            // 1. Call Read Notification API
            readNotificationUseCase(item.id)

            // 2. Locally update read status in state
            val updatedNotifications = viewState.value.notifications.map {
                if (it.id == item.id) it.copy(isRead = true) else it
            }
            setState { copy(notifications = updatedNotifications) }

            // 3. Navigate to corresponding category screen
            setEffect { NotificationInboxContract.Effect.NavigateToCategory(item.category) }
        }
    }

    private fun fetchNotifications(category: NotificationCategory) {
        viewModelScope.launch {
            val categoryKey = if (category == NotificationCategory.ALL) null else category.key
            if (viewState.value.isInit) {
                setState { copy(isLoading = true, isInit = false) }
            }
            when (val result = getNotificationsUseCase(categoryKey)) {
                is ApiResult.Success -> {
                    val filteredNotifications = result.data.notifications.filter {
                        DateUtil.isWithin7Days(it.createdAt)
                    }
                    setState {
                        copy(
                            unreadCount = result.data.unreadCount,
                            retentionDays = result.data.retentionDays,
                            notifications = filteredNotifications
                        )
                    }
                }

                is ApiResult.Error, ApiResult.NetworkError -> {
                    // Handle error if needed
                }
            }
            setState { copy(isLoading = false) }
        }
    }
}
