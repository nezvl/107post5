package com.neva107.a107post5

@Entity(TableName = "post")
data class Post(
    @Primarykey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "caption")
    val caption: String,

    @ColumnInfo(name = "imageUri")
    val imageUri: String

)
