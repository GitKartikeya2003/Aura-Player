package com.example.videoplayer.data

import android.R.attr.id
import android.R.attr.path
import android.R.attr.title
import android.annotation.SuppressLint
import android.app.Application
import android.provider.MediaStore
import android.util.Log
import com.example.videoplayer.data.models.FolderFileModel
import com.example.videoplayer.data.models.VideoFileModels
import com.example.videoplayer.domain.repo.repo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File

class repoImpl : repo {
    @SuppressLint("Recycle")
    override suspend fun getAllVideos(application: Application): Flow<ArrayList<VideoFileModels>> =
        flow {
            val allVideos = ArrayList<VideoFileModels>()

            val projection = arrayOf(
                MediaStore.Video.Media._ID,           // String
                MediaStore.Video.Media.DATA,          // String (path)
                MediaStore.Video.Media.TITLE,         // String
                MediaStore.Video.Media.SIZE,          // Long
                MediaStore.Video.Media.DATE_ADDED,    // Long (seconds since epoch)
                MediaStore.Video.Media.DURATION,      // Long (milliseconds)
                MediaStore.Video.Media.DISPLAY_NAME   // String (filename)
            )

            val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            // Sort by date added, newest first. You can change or remove this.
            val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

            try {
                // Perform the query on a background thread
                val cursor = withContext(Dispatchers.IO) {
                    application.contentResolver.query(
                        uri,
                        projection,
                        null, // selection
                        null, // selectionArgs
                        sortOrder
                    )
                }

                cursor?.use { // Ensures the cursor is closed automatically
                    // Get column indices once
                    val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val pathColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                    val titleColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                    val sizeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                    val dateAddedColumn =
                        it.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                    val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                    val filenameColumn =
                        it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)

                    while (it.moveToNext()) {
                        val id = it.getString(idColumn)
                        val path = it.getString(pathColumn)
                        val title = it.getString(titleColumn)
                        val sizeLong = it.getLong(sizeColumn)
                        val dateAddedLong = it.getLong(dateAddedColumn)
                        val durationMsLong = it.getLong(durationColumn)
                        val filename = it.getString(filenameColumn)

                        // Convert duration from milliseconds (Long) to seconds (Int)
                        // Handle potential null or invalid duration gracefully
                        val durationSeconds = (durationMsLong / 1000).toInt()

                        val videoFile = VideoFileModels(
                            id = id,
                            path = path,
                            title = title ?: filename ?: "Unknown Title", // Fallback for title
                            size = sizeLong.toString(), // Convert Long to String for your model
                            dateAdded = dateAddedLong.toString(), // Convert Long to String
                            filename = filename ?: "Unknown Filename", // Fallback for filename
                            duration = durationSeconds.toString()
                        )
                        allVideos.add(videoFile)
                        Log.d(
                            "RepoImpl",
                            "Fetched video: ${videoFile.path}, Title: ${videoFile.title}, Duration: ${videoFile.duration}s"
                        )
                    }
                } ?: Log.e("RepoImpl", "ContentResolver query returned null cursor.")
            } catch (e: Exception) {
                Log.e("RepoImpl", "Error fetching videos: ${e.message}", e)
                // Optionally emit an empty list or rethrow if you want the ViewModel to handle the error
            }
            Log.d("RepoImpl", "Emitting total videos: ${allVideos.size}")
            emit(allVideos)
        }


    @SuppressLint("Recycle") // Correctly applied
    override suspend fun getAllFolders(application: Application): Flow<ArrayList<FolderFileModel>> =
        // Ensure this matches your interface
        flow {
            val folderMap =
                LinkedHashMap<String, ArrayList<VideoFileModels>>() // Use LinkedHashMap to maintain order

            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DATA,          // Path
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_ADDED,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.DISPLAY_NAME,  // Filename
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME, // Folder name
                MediaStore.Video.Media.BUCKET_ID // Folder ID
            )

            val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            val sortOrder =
                "${MediaStore.Video.Media.BUCKET_DISPLAY_NAME} ASC, ${MediaStore.Video.Media.DATE_ADDED} DESC" // Sort by folder name, then date

            try {
                val cursor = withContext(Dispatchers.IO) {
                    application.contentResolver.query(
                        uri,
                        projection,
                        null,
                        null,
                        sortOrder
                    )
                }

                cursor?.use {
                    val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val pathColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                    val titleColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                    val sizeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                    val dateAddedColumn =
                        it.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                    val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                    val filenameColumn =
                        it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                    val bucketNameColumn =
                        it.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                    // val bucketIdColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID) // Optional: if you need bucket ID

                    while (it.moveToNext()) {
                        val id = it.getString(idColumn)
                        val path = it.getString(pathColumn)
                        val title = it.getString(titleColumn)
                        val sizeLong = it.getLong(sizeColumn)
                        val dateAddedLong = it.getLong(dateAddedColumn)
                        val durationMsLong = it.getLong(durationColumn)
                        val filename = it.getString(filenameColumn)
                        val bucketName = it.getString(bucketNameColumn) ?: "Unknown Folder"
                        // val bucketId = it.getString(bucketIdColumn) // Optional

                        val durationSeconds = (durationMsLong / 1000).toInt()

                        val videoFile = VideoFileModels(
                            id = id,
                            path = path,
                            title = title ?: filename ?: "Unknown Title",
                            size = sizeLong.toString(),
                            dateAdded = dateAddedLong.toString(),
                            filename = filename ?: "Unknown Filename",
                            duration = durationSeconds.toString() // Assuming duration in VideoFileModels is String
                        )

                        // Get or create the list for the current bucketName
                        val videosInFolder = folderMap.getOrPut(bucketName) { ArrayList() }
                        videosInFolder.add(videoFile)
                    }
                } ?: Log.e("RepoImpl", "getAllFolders: ContentResolver query returned null cursor.")

            } catch (e: Exception) {
                Log.e(
                    "RepoImpl",
                    "getAllFolders: Error fetching videos for folders: ${e.message}",
                    e
                )
            }

            // Convert the map to a list of FolderFileModel
            val resultFolders = ArrayList<FolderFileModel>()
            for ((folderName, videosList) in folderMap) {
                if (videosList.isNotEmpty()) {
                    // Use the path of the first video's parent directory as the folder path
                    val firstVideoPath = videosList[0].path
                    val folderPath = firstVideoPath?.let { File(it).parent }

                    resultFolders.add(
                        FolderFileModel(
                            name = folderName,
                            path = folderPath, // Or use videosList[0].path if you prefer a file path
                            videos = videosList,
                            videoCount = videosList.size
                        )
                    )
                }
            }

            Log.d("RepoImpl", "Emitting total folders: ${resultFolders.size}")
            emit(resultFolders)
        }


    override suspend fun getAllVideosInFolder(
        application: Application,
        folderId: String
    ): Flow<ArrayList<VideoFileModels>> = flow {

        val videoInfolderList = ArrayList<VideoFileModels>()

        val projection = arrayOf(

            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.DISPLAY_NAME
        )

        val selection = "${MediaStore.Video.Media.BUCKET_ID} = ?"

        val selectionArgs = arrayOf(folderId)

        val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

        try {
            val cursor = withContext(Dispatchers.IO) {
                application.contentResolver.query(
                    uri,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
                )
            }

            cursor?.use {

                val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)

                val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val filenameColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)

                while (it.moveToNext()) {
                    val id = it.getString(idColumn)
                    val durationMsLong = it.getLong(durationColumn)
                    val filename = it.getString(filenameColumn)

                    val durationSeconds = (durationMsLong / 1000).toInt()

                    val videoFile = VideoFileModels(
                        id = id,
                        path = null,
                        title = filename ?: "Unknown Title",
                        size = null,
                        dateAdded = null,
                        filename = filename ?: "Unknown Filename",
                        duration = durationSeconds.toString()
                    )

                    videoInfolderList.add(videoFile)
                }
            } ?: Log.e(
                "RepoImpl",
                "getAllVideosInFolder: ContentResolver query returned null cursor."
            )
        } catch (e: Exception) {
            Log.e(
                "RepoImpl",
                "getAllVideosInFolder: Error fetching videos for folders: ${e.message}",
                e
            )
        }
        Log.d("RepoImpl", "Emitting ${videoInfolderList.size} videos for folderId $folderId")
        emit(videoInfolderList)
    }
}

