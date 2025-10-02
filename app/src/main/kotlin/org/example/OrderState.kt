sealed class OrderState {
    object Error : OrderState()
    object Pending : OrderState()
    object InPreparation : OrderState()
    object ReadyToWithdraw : OrderState()
}
