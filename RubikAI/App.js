import React, { useRef, useState } from 'react';
import { SafeAreaView, View, Text, TouchableOpacity, StyleSheet, ScrollView, Image, Alert } from 'react-native';
import { CameraView, useCameraPermissions } from 'expo-camera';
import { StatusBar } from 'expo-status-bar';

const SIZES=['2×2','3×3','4×4','5×5','6×6','7×7'];
const FACES=['Trên','Dưới','Trước','Sau','Trái','Phải'];
export default function App(){
 const [permission,requestPermission]=useCameraPermissions();
 const camera=useRef(null);
 const [size,setSize]=useState('3×3');
 const [face,setFace]=useState(0);
 const [photo,setPhoto]=useState(null);
 const [shots,setShots]=useState({});
 const [cameraMode,setCameraMode]=useState(true);
 async function capture(){try{const p=await camera.current.takePictureAsync({quality:.9});setPhoto(p.uri);setShots(v=>({...v,[face]:p.uri}));setCameraMode(false);}catch(e){Alert.alert('Lỗi camera',String(e));}}
 if(!permission)return <SafeAreaView style={s.root}><Text style={s.txt}>Đang kiểm tra camera…</Text></SafeAreaView>;
 if(!permission.granted)return <SafeAreaView style={s.root}><Text style={s.txt}>Cần quyền camera để quét Rubik.</Text><TouchableOpacity style={s.btn} onPress={requestPermission}><Text style={s.btnText}>Cấp quyền camera</Text></TouchableOpacity></SafeAreaView>;
 return <SafeAreaView style={s.root}><StatusBar style="light"/><ScrollView contentContainerStyle={s.content}>
 <Text style={s.kicker}>COMPUTER VISION • CUBE SOLVER</Text><Text style={s.title}>RUBIK <Text style={{color:'#00e5ff'}}>AI</Text></Text><Text style={s.sub}>Quét khối · Đọc màu · Hướng dẫn giải</Text>
 <Text style={s.label}>KÍCH THƯỚC KHỐI</Text><View style={s.row}>{SIZES.map(x=><TouchableOpacity key={x} onPress={()=>{setSize(x);setShots({});setFace(0);setPhoto(null);setCameraMode(true);}} style={[s.pill,size===x&&s.active]}><Text style={s.txt}>{x}</Text></TouchableOpacity>)}</View>
 <Text style={s.label}>CAMERA QUÉT MẶT {face+1}/6 — {FACES[face].toUpperCase()}</Text><View style={s.camera}>{cameraMode?<CameraView ref={camera} style={StyleSheet.absoluteFill} facing="back"/>:photo?<Image source={{uri:photo}} style={StyleSheet.absoluteFill}/>:null}<View pointerEvents="none" style={s.frame}><Text style={s.frameTxt}>ĐẶT MẶT RUBIK VÀO KHUNG</Text></View></View>
 <View style={s.row}>{cameraMode?<TouchableOpacity style={s.btn} onPress={capture}><Text style={s.btnText}>CHỤP MẶT NÀY</Text></TouchableOpacity>:<><TouchableOpacity style={s.pill} onPress={()=>setCameraMode(true)}><Text style={s.txt}>Chụp lại</Text></TouchableOpacity><TouchableOpacity style={s.btn} onPress={()=>{setFace((face+1)%6);setCameraMode(true);setPhoto(null);}}><Text style={s.btnText}>Mặt tiếp theo →</Text></TouchableOpacity></>}</View>
 <Text style={s.label}>TIẾN ĐỘ QUÉT 6 MẶT</Text><View style={s.row}>{FACES.map((f,i)=><TouchableOpacity key={f} onPress={()=>{setFace(i);setPhoto(shots[i]||null);setCameraMode(!shots[i]);}} style={[s.face,face===i&&s.active]}><Text style={s.txt}>{i+1}. {f}</Text><Text style={{color:shots[i]?'#20e69a':'#7e8ba3',fontSize:10}}>{shots[i]?'Đã chụp':'Chưa chụp'}</Text></TouchableOpacity>)}</View>
 <View style={s.note}><Text style={s.noteTitle}>Lưu ý quét</Text><Text style={s.noteTxt}>Giữ camera vuông góc với từng mặt, đủ sáng và không bị lóa. Bản tích hợp hiện lưu ảnh 6 mặt; chưa tự phân loại màu ô. Cần xác nhận trạng thái hợp lệ trước khi solver tạo công thức.</Text></View>
 <TouchableOpacity style={[s.btn,{backgroundColor:'#00d9f5',marginTop:18}]} onPress={()=>Alert.alert('Chưa thể giải tự động','Đã chụp '+Object.keys(shots).length+'/6 mặt. Bộ nhận diện màu và solver cho '+size+' đang là phần cần tích hợp tiếp; ứng dụng chưa tạo công thức giải giả khi chưa có trạng thái Rubik đã kiểm chứng.')}><Text style={[s.btnText,{color:'#04111b'}]}>✦ PHÂN TÍCH & TÌM CÁCH GIẢI</Text></TouchableOpacity>
 <Text style={s.foot}>RUBIK AI 0.1 · Camera + quy trình quét ban đầu. Solver và nhận diện màu tự động chưa hoàn thiện.</Text>
 </ScrollView></SafeAreaView>;
}
const s=StyleSheet.create({root:{flex:1,backgroundColor:'#070b14'},content:{padding:18,paddingBottom:35},kicker:{color:'#6d829f',fontSize:10,letterSpacing:2,fontWeight:'800'},title:{fontSize:34,color:'#f3f8ff',fontWeight:'900',marginTop:6},sub:{color:'#8293ad',marginBottom:20},label:{color:'#8ea1c0',fontWeight:'900',fontSize:11,letterSpacing:1,marginTop:18,marginBottom:10},row:{flexDirection:'row',flexWrap:'wrap',gap:8},pill:{padding:11,backgroundColor:'#111b2b',borderRadius:9,borderWidth:1,borderColor:'#27364d'},active:{borderColor:'#00e5ff'},txt:{color:'#e6f1ff',fontWeight:'700'},btn:{backgroundColor:'#087d91',padding:14,borderRadius:10,alignItems:'center',justifyContent:'center'},btnText:{color:'#fff',fontWeight:'900'},camera:{height:300,backgroundColor:'#111b2b',borderRadius:14,overflow:'hidden',borderWidth:1,borderColor:'#1d5368'},frame:{position:'absolute',left:'15%',right:'15%',top:'17%',bottom:'17%',borderWidth:2,borderColor:'#00e5ff',alignItems:'center',justifyContent:'center'},frameTxt:{color:'#fff',fontSize:10,fontWeight:'900',backgroundColor:'#07121dcc',padding:7},face:{width:'31%',backgroundColor:'#101a29',borderRadius:9,padding:10,borderWidth:1,borderColor:'#26354c',gap:5},note:{marginTop:16,padding:13,backgroundColor:'#111c2c',borderLeftWidth:3,borderLeftColor:'#00e5ff',borderRadius:8},noteTitle:{color:'#eafaff',fontWeight:'800',marginBottom:5},noteTxt:{color:'#91a3bd',fontSize:11,lineHeight:17},foot:{color:'#64748b',fontSize:10,lineHeight:16,marginTop:14}});
