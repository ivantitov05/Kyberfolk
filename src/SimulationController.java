interface SimulationController {
    void onSimulationStart();
    void onSimulationPause();
    void onSimulationReset();
    // void onSatisfactionUpdate(double satisfaction); // Убрать - теперь удовлетворенность обновляется автоматически
}