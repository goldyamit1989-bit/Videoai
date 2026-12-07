package com.example.longvideoai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity:ComponentActivity(){
 override fun onCreate(b:Bundle?){super.onCreate(b);setContent{App()}}
 @Composable fun App(){
  var story by remember{mutableStateOf("")};var duration by remember{mutableIntStateOf(1)}
  var style by remember{mutableStateOf("Cinematic")};var language by remember{mutableStateOf("Hindi")}
  var ratio by remember{mutableStateOf("9:16")};var status by remember{mutableStateOf("Ready")}
  var progress by remember{mutableIntStateOf(0)};var finalUrl by remember{mutableStateOf("")}
  var showSettings by remember{mutableStateOf(false)}
  val scope=rememberCoroutineScope()
  MaterialTheme{Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
    Text("Long Video AI",style=MaterialTheme.typography.headlineMedium)
    TextButton(onClick={showSettings=true}){Text("⚙ Setup")}
   }
   Spacer(Modifier.height(12.dp))
   OutlinedTextField(story,{story=it},Modifier.fillMaxWidth().height(150.dp),label={Text("कहानी / विषय")},placeholder={Text("उदाहरण: एक गाँव के लड़के की प्रेरणादायक कहानी")})
   Spacer(Modifier.height(10.dp));Text("Duration")
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(1,5,10,20).forEach{FilterChip(duration==it,{duration=it},{Text("${it}m")})}}
   Text("Style");Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Cinematic","Realistic","Anime").forEach{FilterChip(style==it,{style=it},{Text(it)})}}
   Text("Language");Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Hindi","English").forEach{FilterChip(language==it,{language=it},{Text(it)})}}
   Text("Ratio");Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("9:16","16:9").forEach{FilterChip(ratio==it,{ratio=it},{Text(it)})}}
   Spacer(Modifier.height(12.dp))
   Button(enabled=story.isNotBlank(),onClick={
    scope.launch(Dispatchers.IO){try{
     status="Creating scenes";progress=2
     val c=JSONObject(Api.createJob(this@MainActivity,story,duration,style,language,ratio));val id=c.getString("jobId");Api.startJob(this@MainActivity,id)
     while(true){delay(5000);val j=JSONObject(Api.getJob(this@MainActivity,id));status=j.optString("status","working");progress=j.optInt("progress",progress)
      if(status=="completed"){finalUrl=j.optString("finalUrl","");break};if(status=="failed")throw Exception(j.optString("error","Generation failed"))}
    }catch(e:Exception){status="Error: ${e.message}"}}}){Text("Generate Long Video")}
   Spacer(Modifier.height(12.dp));LinearProgressIndicator(progress={progress.coerceIn(0,100)/100f},Modifier.fillMaxWidth());Text("$status • $progress%")
   if(finalUrl.isNotBlank()){Spacer(Modifier.height(12.dp));Button(onClick={startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl)))}){Text("▶ Open Final MP4")}}
  }}
  if(showSettings){
   var url by remember{mutableStateOf(Api.backendUrl(this@MainActivity))}
   AlertDialog(onDismissRequest={showSettings=false},title={Text("Backend Setup")},text={Column{Text("सिर्फ backend URL डालें। API keys यहाँ नहीं डालनी हैं।");Spacer(Modifier.height(8.dp));OutlinedTextField(url,{url=it},label={Text("Backend URL")},singleLine=true);Spacer(Modifier.height(8.dp));Text("उदाहरण: https://your-server.example.com")}},confirmButton={TextButton(onClick={Api.saveBackendUrl(this@MainActivity,url);showSettings=false}){Text("Save")}},dismissButton={TextButton(onClick={showSettings=false}){Text("Cancel")}})
  }
 }
}
