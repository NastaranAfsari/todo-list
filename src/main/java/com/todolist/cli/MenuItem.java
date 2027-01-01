package com.todolist.cli;

/** One command of a menu: the key to type, the text to show and the action to run. */
record MenuItem(String key, String title, Runnable action) {
}
