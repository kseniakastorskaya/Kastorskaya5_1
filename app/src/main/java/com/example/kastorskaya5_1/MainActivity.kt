package com.example.kastorskaya5_1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.*

class MainActivity : AppCompatActivity() {

    private lateinit var editFileName: EditText
    private lateinit var editFileContent: EditText
    private lateinit var editFileOutput: EditText
    private lateinit var textStatus: TextView

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
        private const val FILE_NAME_KEY = "SAVED_FILE_NAME"
        private const val FILE_CONTENT_KEY = "SAVED_FILE_CONTENT"
        private const val FILE_OUTPUT_KEY = "SAVED_FILE_OUTPUT"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editFileName = findViewById(R.id.editFileName)
        editFileContent = findViewById(R.id.editFileContent)
        editFileOutput = findViewById(R.id.editFileOutput)
        textStatus = findViewById(R.id.textStatus)

        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnRead = findViewById<Button>(R.id.btnRead)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnAppend = findViewById<Button>(R.id.btnAppend)

        btnSave.setOnClickListener { saveFile() }
        btnRead.setOnClickListener { readFile() }
        btnDelete.setOnClickListener { confirmAndDeleteFile() }
        btnAppend.setOnClickListener { appendToFile() }

        requestStoragePermissions()
    }

    private fun requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            textStatus.text = "Android 11+: Используется Scoped Storage"
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ),
                    PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешения получены", Toast.LENGTH_SHORT).show()
                textStatus.text = "Разрешения получены, можно работать с файлами"
            } else {
                Toast.makeText(this, "Разрешения отклонены!", Toast.LENGTH_LONG).show()
                textStatus.text = "Нет прав на работу с внешней памятью"
            }
        }
    }

    private fun getFile(): File? {
        val fileName = editFileName.text.toString().trim()
        if (fileName.isEmpty()) {
            Toast.makeText(this, "Введите название файла", Toast.LENGTH_SHORT).show()
            return null
        }
        val documentsDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        if (!documentsDir.exists()) {
            documentsDir.mkdirs()
        }
        return File(documentsDir, fileName)
    }

    private fun saveFile() {
        val file = getFile() ?: return
        val content = editFileContent.text.toString()

        if (content.isEmpty()) {
            Toast.makeText(this, "Введите содержимое файла", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            if (!file.exists()) {
                file.createNewFile()
            }
            FileWriter(file).use { writer ->
                writer.write(content)
                writer.flush()
            }
            editFileOutput.setText(content)
            textStatus.text = "Файл создан/перезаписан: ${file.absolutePath}"
            Toast.makeText(this, "Файл сохранен", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            textStatus.text = "Ошибка сохранения: ${e.message}"
            Toast.makeText(this, "Ошибка сохранения файла", Toast.LENGTH_SHORT).show()
        }
    }

    private fun readFile() {
        val file = getFile() ?: return

        if (!file.exists()) {
            textStatus.text = "Файл не найден: ${file.name}"
            editFileOutput.setText("")
            Toast.makeText(this, "Файл не существует", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val content = StringBuilder()
            BufferedReader(FileReader(file)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    content.append(line).append('\n')
                    line = reader.readLine()
                }
            }
            val fileContent = content.toString().trimEnd()
            editFileOutput.setText(fileContent)
            textStatus.text = "Файл прочитан: ${file.name} (${file.length()} байт)"
            Toast.makeText(this, "Файл прочитан", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            textStatus.text = "Ошибка чтения: ${e.message}"
            Toast.makeText(this, "Ошибка чтения файла", Toast.LENGTH_SHORT).show()
        }
    }

    private fun appendToFile() {
        val file = getFile() ?: return
        val contentToAdd = editFileContent.text.toString()

        if (contentToAdd.isEmpty()) {
            Toast.makeText(this, "Введите текст для добавления", Toast.LENGTH_SHORT).show()
            return
        }

        if (!file.exists()) {
            Toast.makeText(this, "Файл не существует. Сначала создайте его.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            FileWriter(file, true).use { writer ->
                writer.append(contentToAdd)
                writer.flush()
            }
            textStatus.text = "Информация добавлена в файл: ${file.name}"
            Toast.makeText(this, "Текст добавлен в конец файла", Toast.LENGTH_SHORT).show()
            readFile()
        } catch (e: IOException) {
            e.printStackTrace()
            textStatus.text = "Ошибка добавления: ${e.message}"
            Toast.makeText(this, "Ошибка добавления информации", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmAndDeleteFile() {
        val file = getFile() ?: return

        if (!file.exists()) {
            Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show()
            textStatus.text = "Файл ${file.name} не существует"
            return
        }

        AlertDialog.Builder(this).apply {
            setTitle("Подтверждение")
            setMessage("Вы уверены, что хотите удалить файл ${file.name}?")
            setPositiveButton("ДА") { dialog, _ ->
                performFileDeletion(file)
                dialog.dismiss()
            }
            setNegativeButton("ОТМЕНА") { dialog, _ ->
                dialog.dismiss()
            }
            show()
        }
    }

    private fun performFileDeletion(file: File) {
        try {
            if (file.delete()) {
                editFileOutput.setText("")
                textStatus.text = "Файл удален: ${file.name}"
                Toast.makeText(this, "File deleted", Toast.LENGTH_SHORT).show()
            } else {
                textStatus.text = "Не удалось удалить файл"
                Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            textStatus.text = "Ошибка: ${e.message}"
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(FILE_NAME_KEY, editFileName.text.toString())
        outState.putString(FILE_CONTENT_KEY, editFileContent.text.toString())
        outState.putString(FILE_OUTPUT_KEY, editFileOutput.text.toString())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        editFileName.setText(savedInstanceState.getString(FILE_NAME_KEY))
        editFileContent.setText(savedInstanceState.getString(FILE_CONTENT_KEY))
        editFileOutput.setText(savedInstanceState.getString(FILE_OUTPUT_KEY))
    }
}