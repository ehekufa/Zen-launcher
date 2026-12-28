package com.kdt.pickafile

import android.content.Context
import android.os.Environment
import android.util.AttributeSet
import android.widget.AdapterView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ipaulpro.afilechooser.FileListAdapter
import git.artdeell.mojo.Tools
import java.io.File

class FileListView : LinearLayout {
    // For list view:
    private var fullPath: File? = null
    private var mainLv: ListView? = null
    private var itemContext: Context? = null

    // For File selected listener:
    private var fileSelectedListener: FileSelectedListener? = null
    private var dialogTitleListener: DialogTitleListener? = null
    private var lockPath: File = File("/")

    // For filtering by file types:
    private val fileSuffixes: Array<String>
    private var showFiles = true
    private var showFolders = true

    constructor(build: AlertDialog) : this(build.context, null, arrayOf<String>()) {
        dialogToTitleListener(build)
    }

    constructor(build: AlertDialog, fileSuffix: String) : this(build.context, null, arrayOf(fileSuffix)) {
        dialogToTitleListener(build)
    }

    constructor(build: AlertDialog, fileSuffixes: Array<String>) : this(build.context, null, fileSuffixes) {
        dialogToTitleListener(build)
    }

    constructor(context: Context) : this(context, null)

    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, arrayOf<String>())

    constructor(context: Context, attrs: AttributeSet?, fileSuffixes: Array<String>) : this(context, attrs, 0, fileSuffixes)

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int, fileSuffixes: Array<String>) :
            super(context, attrs, defStyle) {
        this.fileSuffixes = fileSuffixes
        init(context)
    }

    private fun dialogToTitleListener(dialog: AlertDialog?) {
        if (dialog != null) dialogTitleListener = DialogTitleListener { dialog.setTitle(it) }
    }

    fun init(context: Context) {
        // Main setup:
        itemContext = context

        val layParam = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        orientation = VERTICAL

        val lv = ListView(context)
        mainLv = lv

        lv.onItemClickListener = AdapterView.OnItemClickListener { parent, _, position, _ ->
            val mainFile = File(parent.getItemAtPosition(position).toString())
            if (position == 0 && lockPath != fullPath) {
                parentDir()
            } else {
                listFileAt(mainFile)
            }
        }

        lv.onItemLongClickListener = AdapterView.OnItemLongClickListener { parent, _, position, _ ->
            val mainFile = File(parent.getItemAtPosition(position).toString())
            if (mainFile.isFile) {
                fileSelectedListener!!.onFileLongClick(mainFile, mainFile.absolutePath)
                true
            } else {
                false
            }
        }
        addView(lv, layParam)

        try {
            listFileAt(Environment.getExternalStorageDirectory())
        } catch (e: NullPointerException) {
        } // Android 10+ disallows access to sdcard
    }

    fun setFileSelectedListener(listener: FileSelectedListener?) {
        this.fileSelectedListener = listener
    }

    fun setDialogTitleListener(listener: DialogTitleListener?) {
        this.dialogTitleListener = listener
    }

    fun listFileAt(path: File) {
        try {
            if (path.exists()) {
                if (path.isDirectory) {
                    fullPath = path

                    val listFile = path.listFiles()
                    val fileAdapter = FileListAdapter(itemContext)
                    if (path != lockPath) {
                        fileAdapter.add(File(path, ".."))
                    }

                    if (listFile != null && listFile.isNotEmpty()) {
                        java.util.Arrays.sort(listFile, SortFileName())

                        for (file in listFile) {
                            if (file.isDirectory) {
                                if (showFolders && (!file.name.startsWith(".") || file.name == ".minecraft"))
                                    fileAdapter.add(file)
                                continue
                            }

                            if (showFiles) {
                                if (fileSuffixes.isNotEmpty()) {
                                    for (suffix in fileSuffixes) {
                                        if (file.name.endsWith(".$suffix")) {
                                            fileAdapter.add(file)
                                            break
                                        }
                                    }
                                } else {
                                    fileAdapter.add(file)
                                }
                            }
                        }
                    }
                    mainLv!!.adapter = fileAdapter
                    dialogTitleListener?.onChangeDialogTitle(path.absolutePath)
                } else {
                    fileSelectedListener!!.onFileSelected(path, path.absolutePath)
                }
            } else {
                Toast.makeText(itemContext, "This folder (or file) doesn't exist", Toast.LENGTH_SHORT).show()
                refreshPath()
            }
        } catch (e: Exception) {
            Tools.showError(itemContext, e)
        }
    }

    fun getFullPath(): File? = fullPath

    fun refreshPath() {
        fullPath?.let { listFileAt(it) }
    }

    fun parentDir() {
        val current = fullPath ?: return
        if (current.absolutePath != "/") {
            listFileAt(current.parentFile!!)
        }
    }

    fun lockPathAt(path: File) {
        lockPath = path
        listFileAt(path)
    }

    fun setShowFiles(showFiles: Boolean) {
        this.showFiles = showFiles
    }

    fun setShowFolders(showFolders: Boolean) {
        this.showFolders = showFolders
    }
}
