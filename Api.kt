package com.example.longvideoai

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL

object Api {
 private const val PREFS = "longvideoai"
 private const val KEY_BACKEND = "backend_url"
 private const val DEFAULT_BACKEND = "https://YOUR-BACKEND.example.com"

 fun backendUrl(context: Context): String =
  context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_BACKEND, DEFAULT_BACKEND)!!.trim().trimEnd('/')

 fun saveBackendUrl(context: Context, value: String) {
  context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_BACKEND, value.trim().trimEnd('/')).apply()
 }

 private fun req(url:String,method:String,body:String?=null):String{
  val c=URL(url).openConnection() as HttpURLConnection
  c.requestMethod=method;c.connectTimeout=15000;c.readTimeout=30000
  c.setRequestProperty("Content-Type","application/json")
  if(body!=null){c.doOutput=true;c.outputStream.use{it.write(body.toByteArray())}}
  val s=if(c.responseCode in 200..299)c.inputStream else c.errorStream
  val out=s.bufferedReader().readText()
  if(c.responseCode !in 200..299) error(out)
  return out
 }
 private fun q(s:String)="\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n"," ")+"\""
 fun createJob(context:Context,story:String,duration:Int,style:String,language:String,ratio:String)=req("${backendUrl(context)}/api/jobs","POST","""{"story":${q(story)},"durationMin":$duration,"style":${q(style)},"language":${q(language)},"aspectRatio":${q(ratio)}}""")
 fun startJob(context:Context,id:String)=req("${backendUrl(context)}/api/jobs/$id/start","POST","{}")
 fun getJob(context:Context,id:String)=req("${backendUrl(context)}/api/jobs/$id","GET")
 fun health(context:Context)=req("${backendUrl(context)}/health","GET")
}
