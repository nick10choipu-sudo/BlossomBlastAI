import React, { useRef, useState } from 'react';
import { SafeAreaView, View, Text, TouchableOpacity, StyleSheet, ScrollView, Image, Alert } from 'react-native';
import { CameraView, useCameraPermissions } from 'expo-camera';
import { StatusBar } from 'expo-status-bar';

const SIZES=['2×2','3×3','4×4','5×5','6×6','7×7'];
const FACES=['Trên','Dưới','Trước','Sau','Trái','Phải'];
const ALGORITHMS=[
 {title:'2×2 · Xoay góc tầng cuối (Ortega OLL / Sune)',moves:"R U R' U R U2 R'",tip:'Một công thức định hướng góc vàng thường dùng trong phương pháp Ortega; cần nhận diện đúng mặt U và lặp/đổi hướng theo trường hợp.'},
 {title:'2×2 · Xoay góc vào vị trí (cơ bản)',moves:"R' D' R D",tip:'Công thức thao tác góc trong cách giải từng lớp; không phải lời giải độc lập cho mọi trạng thái 2×2.'},
 {title:'3×3 · Xoay góc trắng vào đúng vị trí',moves:"R' D' R D",tip:'Lặp lại 2–5 lần cho đến khi góc đúng. Giữ viên góc ở vị trí trước-phải-dưới; xoay U để đưa góc tiếp theo vào.'},
 {title:'3×3 · Tầng giữa — cạnh sang phải',moves:"U R U' R' U' F' U F",tip:'Đưa cạnh cần ghép lên tầng trên, màu mặt trước trùng tâm trước rồi thực hiện.'},
 {title:'3×3 · Tầng giữa — cạnh sang trái',moves:"U' L' U L U F U' F'",tip:'Dùng khi cạnh tầng trên cần đưa vào khe trái.'},
 {title:'3×3 · Tạo dấu cộng vàng',moves:"F R U R' U' F'",tip:'Lặp tùy trường hợp (chấm, chữ L, đường thẳng); đặt mẫu đúng hướng trước khi làm.'},
 {title:'3×3 · Định hướng góc vàng (Sune)',moves:"R U R' U R U2 R'",tip:'Dùng để xoay mặt vàng lên trên; cần đặt góc chưa đúng ở vị trí phù hợp.'},
 {title:'4×4 · OLL parity (một cạnh bị lật)',moves:"Rw U2 x Rw U2 Rw U2 Rw' U2 Lw U2 Rw' U2 Rw U2 Rw' U2 Rw'",tip:'Chỉ dùng khi đã ghép tâm/cạnh và xuất hiện trường hợp parity. Rw/Lw là xoay 2 lớp; x là xoay cả khối.'},
 {title:'4×4 · PLL parity (hai cạnh đổi chỗ)',moves:"2R2 U2 2R2 Uw2 2R2 Uw2",tip:'Công thức minh họa cho trường hợp parity; cần xác định đúng vị trí và quy ước lớp trước khi áp dụng.'},
 {title:'5×5–7×7 · Phương pháp Reduction',moves:'1. Giải 6 tâm → 2. Ghép đủ 12 cạnh → 3. Giải như 3×3',tip:'Với 6×6 và 7×7, cũng giảm về 3×3 sau khi ghép tâm và cạnh. Có thể phát sinh parity ở khối chẵn.'}
];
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
 <Text style={s.kicker}>COMPUTER VISION • CUBE SOLVER</Text><Text style={s.title}>RUBIK <Text style={{color:'#00e5ff'}}>AI</Text></Text><Text style={s.sub}>Quét khối · Công thức giải · Hỗ trợ 2×2 đến 7×7</Text>
 <Text style={s.label}>KÍCH THƯỚC KHỐI</Text><View style={s.row}>{SIZES.map(x=><TouchableOpacity key={x} onPress={()=>{setSize(x);setShots({});setFace(0);setPhoto(null);setCameraMode(true);}} style={[s.pill,size===x&&s.active]}><Text style={s.txt}>{x}</Text></TouchableOpacity>)}</View>
 <Text style={s.label}>CAMERA QUÉT MẶT {face+1}/6 — {FACES[face].toUpperCase()}</Text><View style={s.camera}>{cameraMode?<CameraView ref={camera} style={StyleSheet.absoluteFill} facing="back"/>:photo?<Image source={{uri:photo}} style={StyleSheet.absoluteFill}/>:null}<View pointerEvents="none" style={s.frame}><Text style={s.frameTxt}>ĐẶT MẶT RUBIK VÀO KHUNG</Text></View></View>
 <View style={s.row}>{cameraMode?<TouchableOpacity style={s.btn} onPress={capture}><Text style={s.btnText}>CHỤP MẶT NÀY</Text></TouchableOpacity>:<><TouchableOpacity style={s.pill} onPress={()=>setCameraMode(true)}><Text style={s.txt}>Chụp lại</Text></TouchableOpacity><TouchableOpacity style={s.btn} onPress={()=>{setFace((face+1)%6);setCameraMode(true);setPhoto(null);}}><Text style={s.btnText}>Mặt tiếp theo →</Text></TouchableOpacity></>}</View>
 <Text style={s.label}>TIẾN ĐỘ QUÉT 6 MẶT</Text><View style={s.row}>{FACES.map((f,i)=><TouchableOpacity key={f} onPress={()=>{setFace(i);setPhoto(shots[i]||null);setCameraMode(!shots[i]);}} style={[s.face,face===i&&s.active]}><Text style={s.txt}>{i+1}. {f}</Text><Text style={{color:shots[i]?'#20e69a':'#7e8ba3',fontSize:10}}>{shots[i]?'Đã chụp':'Chưa chụp'}</Text></TouchableOpacity>)}</View>
 <TouchableOpacity style={[s.btn,{backgroundColor:'#00d9f5',marginTop:18}]} onPress={()=>Alert.alert('Chưa thể tính lời giải tự động','Đã lưu '+Object.keys(shots).length+'/6 ảnh. Hiện ứng dụng đã có thư viện công thức tham khảo bên dưới, nhưng chưa đọc chính xác từng ô màu từ ảnh để dựng trạng thái khối. Không nên đưa ra chuỗi nước đi khi trạng thái chưa được xác thực.')}><Text style={[s.btnText,{color:'#04111b'}]}>✦ PHÂN TÍCH & TÌM CÁCH GIẢI</Text></TouchableOpacity>
 <Text style={s.section}>THƯ VIỆN CÔNG THỨC GIẢI</Text><Text style={s.sub}>Chọn đúng trường hợp trước khi áp dụng. Dấu ' là ngược chiều kim đồng hồ; số 2 là xoay 180°.</Text>
 {ALGORITHMS.filter(a=>size==='2×2'?a.title.startsWith('2×2'):a.title.startsWith('3×3')||a.title.includes('4×4')||a.title.includes('Reduction')).map((a,i)=><View key={a.title} style={s.alg}><Text style={s.algTitle}>{a.title}</Text><Text selectable style={s.moves}>{a.moves}</Text><Text style={s.noteTxt}>{a.tip}</Text></View>)}
 <View style={s.note}><Text style={s.noteTitle}>Cách giải khối lớn {size}</Text><Text style={s.noteTxt}>Khối 4×4–7×7 thường dùng Reduction: giải tâm, ghép các mảnh cạnh thành 12 cạnh hoàn chỉnh, sau đó giải như 3×3. Khối chẵn 4×4/6×6 có thể gặp parity. Công thức ở đây là tài liệu hướng dẫn, không phải lời giải được tính từ ảnh Rubik của bạn.</Text></View>
 <Text style={s.foot}>RUBIK AI 0.2 · Đã thêm thư viện công thức tham khảo. Nhận diện màu và solver tự động vẫn đang phát triển.</Text>
 </ScrollView></SafeAreaView>;
}
const s=StyleSheet.create({root:{flex:1,backgroundColor:'#070b14'},content:{padding:18,paddingBottom:35},kicker:{color:'#6d829f',fontSize:10,letterSpacing:2,fontWeight:'800'},title:{fontSize:34,color:'#f3f8ff',fontWeight:'900',marginTop:6},sub:{color:'#8293ad',marginBottom:14,lineHeight:18},section:{color:'#00e5ff',fontSize:17,fontWeight:'900',marginTop:24,marginBottom:6},label:{color:'#8ea1c0',fontWeight:'900',fontSize:11,letterSpacing:1,marginTop:18,marginBottom:10},row:{flexDirection:'row',flexWrap:'wrap',gap:8},pill:{padding:11,backgroundColor:'#111b2b',borderRadius:9,borderWidth:1,borderColor:'#27364d'},active:{borderColor:'#00e5ff'},txt:{color:'#e6f1ff',fontWeight:'700'},btn:{backgroundColor:'#087d91',padding:14,borderRadius:10,alignItems:'center',justifyContent:'center'},btnText:{color:'#fff',fontWeight:'900'},camera:{height:300,backgroundColor:'#111b2b',borderRadius:14,overflow:'hidden',borderWidth:1,borderColor:'#1d5368'},frame:{position:'absolute',left:'15%',right:'15%',top:'17%',bottom:'17%',borderWidth:2,borderColor:'#00e5ff',alignItems:'center',justifyContent:'center'},frameTxt:{color:'#fff',fontSize:10,fontWeight:'900',backgroundColor:'#07121dcc',padding:7},face:{width:'31%',backgroundColor:'#101a29',borderRadius:9,padding:10,borderWidth:1,borderColor:'#26354c',gap:5},alg:{marginTop:10,padding:13,backgroundColor:'#101b2b',borderRadius:10,borderWidth:1,borderColor:'#263a55',gap:8},algTitle:{color:'#eafaff',fontWeight:'900'},moves:{color:'#00e5ff',fontSize:15,fontWeight:'900',lineHeight:22},note:{marginTop:16,padding:13,backgroundColor:'#111c2c',borderLeftWidth:3,borderLeftColor:'#00e5ff',borderRadius:8},noteTitle:{color:'#eafaff',fontWeight:'800',marginBottom:5},noteTxt:{color:'#91a3bd',fontSize:11,lineHeight:17},foot:{color:'#64748b',fontSize:10,lineHeight:16,marginTop:14}});
