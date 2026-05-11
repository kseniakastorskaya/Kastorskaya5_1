package com.example.kastorskaya5_1

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.BufferedReader
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var editFileName: EditText
    private lateinit var editFileContent: EditText
    private lateinit var editFileOutput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        editFileName = findViewById(R.id.editFileName)
        editFileContent = findViewById(R.id.editFileContent)
        editFileOutput = findViewById(R.id.editFileOutput)

        val btnSave: Button = findViewById(R.id.btnSave)
        val btnRead: Button = findViewById(R.id.btnRead)
        val btnDelete: Button = findViewById(R.id.btnDelete)
        val btnAppend: Button = findViewById(R.id.btnAppend)

        btnSave.setOnClickListener { saveFile() }
        btnRead.setOnClickListener { readFile() }
        btnDelete.setOnClickListener { confirmAndDeleteFile() }
        btnAppend.setOnClickListener { appendToFile() }

    }

    private fun getFileName(): String {
        val name = editFileName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "Введите название файла", Toast.LENGTH_SHORT).show()
            return ""
        }
        return name
    }

    private fun saveFile() {
        val fileName = getFileName()
        if (fileName.isEmpty()) return

        val content = editFileContent.text.toString()
        try {
            openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
                output.write(content.toByteArray())
            }
            Toast.makeText(this, "Файл сохранен", Toast.LENGTH_SHORT).show()
            editFileOutput.setText(content)
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show()
        }
    }

    private fun readFile() {
        val fileName = getFileName()
        if (fileName.isEmpty()) return

        val stringBuilder = StringBuilder()
        try {
            openFileInput(fileName).use { inputStream ->
                InputStreamReader(inputStream, Charsets.UTF_8).use { reader ->
                    BufferedReader(reader).use { bufferedReader ->
                        var line: String? = bufferedReader.readLine()
                        while (line != null) {
                            stringBuilder.append(line).append('\n')
                            line = bufferedReader.readLine()
                        }
                    }
                }
            }
            val fileContent = stringBuilder.toString().trimEnd()
            editFileOutput.setText(fileContent)
            Toast.makeText(this, "Файл прочитан", Toast.LENGTH_SHORT).show()
        } catch (e: FileNotFoundException) {
            Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show()
            editFileOutput.setText("")
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка чтения", Toast.LENGTH_SHORT).show()
        }
    }

    private fun appendToFile() {
        val fileName = getFileName()
        if (fileName.isEmpty()) return

        val contentToAdd = editFileContent.text.toString()
        if (contentToAdd.isEmpty()) {
            Toast.makeText(this, "Введите текст для добавления", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            openFileOutput(fileName, Context.MODE_APPEND or Context.MODE_PRIVATE).use { output ->
                output.write(contentToAdd.toByteArray())
            }
            Toast.makeText(this, "Текст добавлен в конец файла", Toast.LENGTH_SHORT).show()
            readFile()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка добавления", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmAndDeleteFile() {
        val fileName = getFileName()
        if (fileName.isEmpty()) return

        val file = File(filesDir, fileName)
        if (!file.exists()) {
            Toast.makeText(this, "Файл не существует", Toast.LENGTH_SHORT).show()
            return
        }

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Подтверждение")
        builder.setMessage("Вы уверены, что хотите удалить файл $fileName?")
        builder.setPositiveButton("ДА") { dialog: DialogInterface, _: Int ->
            performFileDeletion(fileName)
            dialog.dismiss()
        }
        builder.setNegativeButton("ОТМЕНА") { dialog: DialogInterface, _: Int ->
            dialog.dismiss()
        }
        builder.show()
    }

    private fun performFileDeletion(fileName: String) {
        val file = File(filesDir, fileName)
        val deleted = file.delete()
        if (deleted) {
            Toast.makeText(this, "Файл удален", Toast.LENGTH_SHORT).show()
            editFileOutput.setText("")
            editFileContent.setText("")
        } else {
            Toast.makeText(this, "Не удалось удалить файл", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("SAVED_FILE_NAME", editFileName.text.toString())
        outState.putString("SAVED_FILE_CONTENT", editFileContent.text.toString())
        outState.putString("SAVED_FILE_OUTPUT", editFileOutput.text.toString())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        editFileName.setText(savedInstanceState.getString("SAVED_FILE_NAME"))
        editFileContent.setText(savedInstanceState.getString("SAVED_FILE_CONTENT"))
        editFileOutput.setText(savedInstanceState.getString("SAVED_FILE_OUTPUT"))
    }

}