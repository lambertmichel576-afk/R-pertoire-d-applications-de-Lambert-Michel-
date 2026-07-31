package com.example.photogallery

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: TextView
    private lateinit var adapter: PhotoAdapter
    private val photoList = mutableListOf<Uri>()
    private lateinit var prefsHelper: PhotoPrefsHelper

    // يفتح معرض الصور ويسمح باختيار أكثر من صورة
    private val pickImagesLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            for (uri in uris) {
                // نحتفظ بصلاحية الوصول للصورة حتى بعد إغلاق التطبيق
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: SecurityException) {
                    // بعض المصادر لا تدعم الصلاحية الدائمة، نتجاهل ونكمل
                }
                photoList.add(0, uri)
            }
            prefsHelper.savePhotos(photoList)
            refreshUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefsHelper = PhotoPrefsHelper(this)
        recyclerView = findViewById(R.id.photoRecyclerView)
        emptyState = findViewById(R.id.emptyState)
        val addButton: Button = findViewById(R.id.addPhotoButton)

        recyclerView.layoutManager = GridLayoutManager(this, 3)
        adapter = PhotoAdapter(photoList) { uri ->
            confirmDelete(uri)
        }
        recyclerView.adapter = adapter

        photoList.addAll(prefsHelper.loadPhotos())
        refreshUI()

        addButton.setOnClickListener {
            pickImagesLauncher.launch("image/*")
        }
    }

    private fun confirmDelete(uri: Uri) {
        AlertDialog.Builder(this)
            .setTitle("حذف الصورة")
            .setMessage("هل تريد حذف هذه الصورة؟")
            .setPositiveButton("حذف") { _, _ ->
                photoList.remove(uri)
                prefsHelper.savePhotos(photoList)
                refreshUI()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun refreshUI() {
        adapter.notifyDataSetChanged()
        emptyState.visibility = if (photoList.isEmpty()) View.VISIBLE else View.GONE
        recyclerView.visibility = if (photoList.isEmpty()) View.GONE else View.VISIBLE
    }
}

// المحول (Adapter) المسؤول عن عرض كل صورة داخل الشبكة
class PhotoAdapter(
    private val photos: List<Uri>,
    private val onDeleteClick: (Uri) -> Unit
) : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    class PhotoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.photoImageView)
        val deleteButton: TextView = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_photo, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val uri = photos[position]
        holder.imageView.setImageURI(uri)
        holder.deleteButton.setOnClickListener { onDeleteClick(uri) }
    }

    override fun getItemCount(): Int = photos.size
}
