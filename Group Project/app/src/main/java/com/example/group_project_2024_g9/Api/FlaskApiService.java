package com.example.group_project_2024_g9.Api;


import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface FlaskApiService {
    @Multipart
    @POST("/predict")
    Call<ResponseBody> predict(@Part MultipartBody.Part file);
}

