package org.example

import java.text.SimpleDateFormat
import java.util.*
import kotlin.system.exitProcess

data class Task(
    val id: Int,
    var title: String,
    var description: String,
    var priority: String,
    var dueDate: String,
    var isCompleted: Boolean,
    var category: String,
    val createdAt: String
)

// Приоритеты с эмодзи согласно ТЗ
val priorities = listOf("Низкий 🔵", "Средний 🟡", "Высокий 🟠", "Срочный 🔴")
val defaultCategories = listOf("Работа 💼", "Личное 🏠", "Учеба 📚", "Здоровье 💊", "Финансы 💰")

val tasks = mutableListOf<Task>()
var nextId = 1
val dateFormat = SimpleDateFormat("dd.MM.yyyy")

fun getCurrentDate(): String = dateFormat.format(Date())

fun validateTitle(title: String): Boolean = title.isNotBlank()

fun validatePriority(priority: String): Boolean = priorities.any { it.startsWith(priority.substringBefore(" ")) }

fun validateCategory(category: String): Boolean {
    val categoryName = category.substringBefore(" ")
    return defaultCategories.any { it.startsWith(categoryName) } || category.isNotBlank()
}

fun validateDate(dateString: String): Boolean {
    return try {
        dateFormat.isLenient = false
        dateFormat.parse(dateString)
        true
    } catch (e: Exception) {
        false
    }
}

fun isOverdue(dueDate: String): Boolean {
    return try {
        val due = dateFormat.parse(dueDate)
        val current = dateFormat.parse(getCurrentDate())
        due.before(current)
    } catch (e: Exception) {
        false
    }
}

fun createTask(title: String, description: String, priority: String, dueDate: String, category: String): Task {
    val task = Task(
        id = nextId++,
        title = title.trim(),
        description = description.trim(),
        priority = priority,
        dueDate = dueDate,
        isCompleted = false,
        category = category,
        createdAt = getCurrentDate()
    )
    tasks.add(task)
    return task
}

fun findTaskById(id: Int): Task? = tasks.find { it.id == id }

fun updateTask(
    task: Task,
    newTitle: String,
    newDescription: String,
    newPriority: String,
    newDueDate: String,
    newCategory: String
): Boolean {
    return if (validateTitle(newTitle) && validatePriority(newPriority) &&
        validateCategory(newCategory) && validateDate(newDueDate)) {
        task.title = newTitle.trim()
        task.description = newDescription.trim()
        task.priority = newPriority
        task.dueDate = newDueDate
        task.category = newCategory
        true
    } else {
        false
    }
}

fun deleteTask(id: Int): Boolean {
    val task = findTaskById(id)
    return task?.let {
        tasks.remove(it)
        true
    } ?: false
}

fun markTaskCompleted(id: Int): Boolean {
    val task = findTaskById(id)
    task?.let {
        it.isCompleted = true
        return true
    }
    return false
}

fun searchTasks(query: String): List<Task> {
    val lowerQuery = query.lowercase()
    return tasks.filter {
        it.title.lowercase().contains(lowerQuery) || it.description.lowercase().contains(lowerQuery)
    }
}

fun filterTasksByStatus(showCompleted: Boolean?): List<Task> = when (showCompleted) {
    true -> tasks.filter { it.isCompleted }
    false -> tasks.filter { !it.isCompleted }
    null -> tasks
}

fun filterTasksByCategory(category: String): List<Task> {
    val categoryName = category.substringBefore(" ")
    return tasks.filter { it.category.startsWith(categoryName) }
}

fun filterTasksByPriority(priority: String): List<Task> {
    val priorityName = priority.substringBefore(" ")
    return tasks.filter { it.priority.startsWith(priorityName) }
}

fun getOverdueTasks(): List<Task> = tasks.filter { !it.isCompleted && isOverdue(it.dueDate) }

fun getTaskStatistics(): Map<String, Any> {
    val total = tasks.size
    val completed = tasks.count { it.isCompleted }
    val active = total - completed
    val completionRate = if (total > 0) (completed.toDouble() / total * 100) else 0.0
    val overdueCount = getOverdueTasks().size

    val priorityDistribution = mutableMapOf<String, Int>()
    priorities.forEach { priority ->
        priorityDistribution[priority] = tasks.count { it.priority == priority }
    }

    val categoryDistribution = mutableMapOf<String, Int>()
    val allCategories = tasks.map { it.category }.distinct()
    allCategories.forEach { category ->
        categoryDistribution[category] = tasks.count { it.category == category }
    }

    return mapOf(
        "total" to total,
        "completed" to completed,
        "active" to active,
        "completionRate" to completionRate,
        "priorityDistribution" to priorityDistribution,
        "categoryDistribution" to categoryDistribution,
        "overdueCount" to overdueCount
    )
}

fun formatTaskForList(task: Task): String {
    val status = if (task.isCompleted) "✅ [ВЫПОЛНЕНО]" else "⏳ [АКТИВНА]"
    val overdue = if (!task.isCompleted && isOverdue(task.dueDate)) " ⚠️ [ПРОСРОЧЕНО]" else ""

    return """
        🆔 ID: ${task.id} $status$overdue
        📋 Название: ${task.title}
        📝 Описание: ${if (task.description.isBlank()) "Нет описания" else task.description}
        🏷️  Категория: ${task.category} | 📅 Срок: ${task.dueDate} | ${task.priority}
        🕒 Создана: ${task.createdAt}
        ${"-".repeat(60)}
    """.trimIndent()
}

fun displayTasks(taskList: List<Task>) {
    if (taskList.isEmpty()) {
        println("❌ Задачи не найдены")
        return
    }
    println("\n📊 Найдено задач: ${taskList.size}")
    println("=" .repeat(60))
    taskList.forEach { println(formatTaskForList(it)) }
}

fun displayTasksByCategory() {
    if (tasks.isEmpty()) {
        println("❌ Задачи не найдены")
        return
    }

    val groupedTasks = tasks.groupBy { it.category }
    println("\n📂 ЗАДАЧИ ПО КАТЕГОРИЯМ")
    println("=" .repeat(60))

    groupedTasks.forEach { (category, taskList) ->
        println("\n${category} (${taskList.size})")
        println("-".repeat(60))
        taskList.forEach { task ->
            val status = if (task.isCompleted) "✅" else "⏳"
            val overdue = if (!task.isCompleted && isOverdue(task.dueDate)) " ⚠️" else ""
            println("  $status ID:${task.id} - ${task.title}$overdue")
        }
    }
}

fun displayStatistics() {
    val stats = getTaskStatistics()

    println("""
        
        📊 СТАТИСТИКА СИСТЕМЫ
        ${"=".repeat(60)}
        📈 Всего задач: ${stats["total"]}
        ✅ Выполнено: ${stats["completed"]}
        ⏳ Активных: ${stats["active"]}
        📊 Процент выполнения: ${"%.1f".format(stats["completionRate"])}%
        ⚠️  Просрочено: ${stats["overdueCount"]}
        
        🎯 Распределение по приоритетам:
    """.trimIndent())

    val priorityDist = stats["priorityDistribution"] as Map<String, Int>
    priorityDist.forEach { (priority, count) ->
        println("   $priority: $count")
    }

    println("\n📂 Распределение по категориям:")
    val categoryDist = stats["categoryDistribution"] as Map<String, Int>
    categoryDist.forEach { (category, count) ->
        println("   $category: $count")
    }
    println("=" .repeat(60))
}

fun readNonEmptyString(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readLine()?.trim()
        if (!input.isNullOrEmpty()) return input
        println("❌ Ошибка: поле не может быть пустым")
    }
}

fun readOptionalString(prompt: String): String {
    print(prompt)
    return readLine()?.trim() ?: ""
}

fun selectFromList(options: List<String>, prompt: String): String {
    println(prompt)
    options.forEachIndexed { index, option -> println("  ${index + 1}. $option") }

    while (true) {
        print("➡️  Выберите вариант (1-${options.size}): ")
        val input = readLine()?.toIntOrNull()
        if (input != null && input in 1..options.size) return options[input - 1]
        println("❌ Неверный выбор")
    }
}

fun readDate(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readLine()?.trim()
        if (!input.isNullOrEmpty() && validateDate(input)) return input
        println("❌ Неверный формат даты. Используйте ДД.ММ.ГГГГ")
    }
}

fun confirmAction(prompt: String): Boolean {
    print("$prompt (введите 'да' для подтверждения): ")
    return readLine()?.trim()?.lowercase() == "да"
}

fun showMainMenu() {
    println("""
        
        ╔════════════════════════════════════════════════════════════╗
        ║            To-Do List Manager - Управление задачами        ║
        ╚════════════════════════════════════════════════════════════╝
        
        👁️  1. Просмотреть задачи
        ➕ 2. Добавить задачу
        ✏️  3. Редактировать задачу
        ✅ 4. Отметить задачу выполненной
        🗑️  5. Удалить задачу
        🔍 6. Поиск задач
        📊 7. Статистика
        🚪 8. Выход
        
    """.trimIndent())
}

fun handleViewTasks() {
    println("\n👁️  РЕЖИМ ПРОСМОТРА")
    println("=" .repeat(60))
    println("  1. 📋 Все задачи")
    println("  2. ⏳ Только активные")
    println("  3. ✅ Только выполненные")
    println("  4. ⚠️  Просроченные")
    println("  5. 📂 По категориям")
    println("  6. 🎯 Фильтр по приоритету")
    println("  7. 🏷️  Фильтр по категории")

    print("➡️  Выберите действие: ")
    when (readLine()?.toIntOrNull()) {
        1 -> displayTasks(tasks)
        2 -> displayTasks(filterTasksByStatus(false))
        3 -> displayTasks(filterTasksByStatus(true))
        4 -> displayTasks(getOverdueTasks())
        5 -> displayTasksByCategory()
        6 -> {
            val priority = selectFromList(priorities, "\n🎯 Выберите приоритет:")
            displayTasks(filterTasksByPriority(priority))
        }
        7 -> {
            val category = selectFromList(defaultCategories, "\n🏷️  Выберите категорию:")
            displayTasks(filterTasksByCategory(category))
        }
        else -> println("❌ Неверный выбор")
    }
}

fun handleAddTask() {
    println("\n➕ ДОБАВЛЕНИЕ НОВОЙ ЗАДАЧИ")
    println("=" .repeat(60))

    val title = readNonEmptyString("📋 Название задачи: ")
    val description = readOptionalString("📝 Описание (опционально): ")
    val priority = selectFromList(priorities, "\n🎯 Выберите приоритет:")
    val dueDate = readDate("📅 Дата выполнения (ДД.ММ.ГГГГ): ")

    val categories = defaultCategories + "➕ Другая"
    val selectedCategory = selectFromList(categories, "\n🏷️  Выберите категорию:")

    val category = if (selectedCategory == "➕ Другая") {
        val customCategory = readNonEmptyString("📝 Введите название категории: ")
        val emoji = readOptionalString("😊 Введите эмодзи для категории (опционально): ")
        if (emoji.isNotBlank()) "$emoji $customCategory" else customCategory
    } else {
        selectedCategory
    }

    val task = createTask(title, description, priority, dueDate, category)
    println("\n✅ Задача успешно создана!")
    println("=" .repeat(60))
    println(formatTaskForList(task))
}

fun handleEditTask() {
    println("\n✏️  РЕДАКТИРОВАНИЕ ЗАДАЧИ")
    println("=" .repeat(60))
    print("🆔 Введите ID задачи: ")
    val taskId = readLine()?.toIntOrNull() ?: run {
        println("❌ Неверный ID")
        return
    }

    val task = findTaskById(taskId) ?: run {
        println("❌ Задача не найдена")
        return
    }

    if (task.isCompleted) {
        println("⛔ Нельзя редактировать выполненную задачу")
        return
    }

    println("\n📄 Текущие данные:")
    println(formatTaskForList(task))
    println("\n✏️  Введите новые данные (Enter - оставить без изменений):")

    val newTitle = readOptionalString("📋 Название [${task.title}]: ").ifBlank { task.title }
    val newDescription = readOptionalString("📝 Описание [${task.description}]: ").ifBlank { task.description }
    val newPriority = selectFromList(priorities, "\n🎯 Приоритет [${task.priority}]:")
    val newDueDate = readDate("📅 Дата [${task.dueDate}] (ДД.ММ.ГГГГ): ")

    val categories = defaultCategories + "➕ Другая"
    val selectedCategory = selectFromList(categories, "\n🏷️  Категория [${task.category}]:")

    val newCategory = if (selectedCategory == "➕ Другая") {
        readNonEmptyString("📝 Новая категория: ")
    } else {
        selectedCategory
    }

    if (updateTask(task, newTitle, newDescription, newPriority, newDueDate, newCategory)) {
        println("\n✅ Задача успешно обновлена!")
        println(formatTaskForList(task))
    } else {
        println("❌ Ошибка при обновлении")
    }
}

fun handleCompleteTask() {
    println("\n✅ ОТМЕТКА ЗАДАЧИ ВЫПОЛНЕННОЙ")
    println("=" .repeat(60))
    print("🆔 Введите ID задачи: ")
    val taskId = readLine()?.toIntOrNull() ?: run {
        println("❌ Неверный ID")
        return
    }

    val task = findTaskById(taskId)
    if (task == null) {
        println("❌ Задача не найдена")
        return
    }

    if (task.isCompleted) {
        println("ℹ️  Задача уже выполнена")
        return
    }

    println("\n📄 Задача для отметки:")
    println(formatTaskForList(task))

    if (confirmAction("\n✅ Отметить как выполненную?")) {
        if (markTaskCompleted(taskId)) {
            println("✅ Задача отмечена как выполненная!")
        } else {
            println("❌ Ошибка при отметке")
        }
    } else {
        println("🚫 Операция отменена")
    }
}

fun handleDeleteTask() {
    println("\n🗑️  УДАЛЕНИЕ ЗАДАЧИ")
    println("=" .repeat(60))
    print("🆔 Введите ID задачи: ")
    val taskId = readLine()?.toIntOrNull() ?: run {
        println("❌ Неверный ID")
        return
    }

    val task = findTaskById(taskId) ?: run {
        println("❌ Задача не найдена")
        return
    }

    println("\n⚠️  Удалить задачу:")
    println(formatTaskForList(task))

    if (confirmAction("\n🗑️  Подтвердите удаление")) {
        if (deleteTask(taskId)) {
            println("✅ Задача успешно удалена!")
        } else {
            println("❌ Ошибка при удалении")
        }
    } else {
        println("🚫 Удаление отменено")
    }
}

fun handleSearchTasks() {
    println("\n🔍 ПОИСК ЗАДАЧ")
    println("=" .repeat(60))
    print("🔍 Введите запрос: ")
    val query = readLine()?.trim() ?: ""

    if (query.isBlank()) {
        println("❌ Запрос не может быть пустым")
        return
    }

    val results = searchTasks(query)
    if (results.isEmpty()) {
        println("❌ Задачи не найдены по запросу: \"$query\"")
    } else {
        println("✅ Найдено задач: ${results.size}")
        displayTasks(results)
    }
}

fun main() {
    println("""
        ╔═══════════════════════════════════════════════════╗
        ║      Добро пожаловать в To-Do List Manager!       ║
        ║     Система управления персональными задачами     ║
        ╚═══════════════════════════════════════════════════╝
    """.trimIndent())

    // Тестовые данные
    createTask("Изучить Kotlin", "Освоить функциональное программирование", "Высокий 🟠", "30.12.2024", "Учеба 📚")
    createTask("Купить продукты", "Молоко, хлеб, фрукты", "Средний 🟡", "20.12.2024", "Личное 🏠")
    createTask("Написать отчет", "Квартальный отчет по проекту", "Срочный 🔴", "15.12.2024", "Работа 💼")

    while (true) {
        showMainMenu()
        print("➡️  Выберите действие: ")

        when (readLine()?.toIntOrNull()) {
            1 -> handleViewTasks()
            2 -> handleAddTask()
            3 -> handleEditTask()
            4 -> handleCompleteTask()
            5 -> handleDeleteTask()
            6 -> handleSearchTasks()
            7 -> displayStatistics()
            8 -> {
                println("\n👋 До свидания! Спасибо за использование TaskMaster!")
                exitProcess(0)
            }
            else -> println("❌ Неверный выбор. Попробуйте снова.")
        }

        println("\n⏸️  Нажмите Enter для продолжения...")
        readLine()
    }
}