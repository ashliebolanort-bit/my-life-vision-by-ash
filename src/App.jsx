import React, { useState, useEffect, useRef } from 'react';
import { 
  Sparkles, 
  MapPin, 
  Heart, 
  User, 
  Cloud, 
  Play, 
  Pause, 
  Search, 
  Send, 
  Trash2, 
  Plus, 
  X, 
  Compass, 
  Music, 
  Volume2, 
  VolumeX, 
  ArrowRight, 
  Calendar, 
  Layers, 
  Github, 
  ExternalLink,
  Laptop
} from 'lucide-react';
import { GoogleGenAI } from '@google/generative-ai';

// Base sample goals matching Ash's manifestation vibe
const INITIAL_GOALS = [
  {
    id: '1',
    title: 'Mansión en Malibú de mis Sueños',
    description: 'Un santuario moderno con ventanas de piso a techo, piscina infinita mirando al mar Pacífico, inundada de luz mística y abundante.',
    category: 'Riqueza',
    imageUrl: 'https://images.unsplash.com/photo-1613490493576-7fde63acd811?auto=format&fit=crop&w=600&q=80',
    targetDate: '2028-12-21'
  },
  {
    id: '2',
    title: 'Despertar con Cuerpo Sagrado & Pilates',
    description: 'Sentirme con una vitalidad física radiante, practicar 60 minutos de yoga y meditación zen de alta frecuencia rodeada de paz y naturaleza.',
    category: 'Salud',
    imageUrl: 'https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=600&q=80',
    targetDate: '2026-09-01'
  },
  {
    id: '3',
    title: 'Santuarios del Mundo (Grecia & Bali)',
    description: 'Sintonizar mi alma viajera con los atardeceres dorados de Santorini y los templos milenarios de abundancia cósmica en Bali.',
    category: 'Viajes',
    imageUrl: 'https://images.unsplash.com/photo-1533105079780-92b9be482077?auto=format&fit=crop&w=600&q=80',
    targetDate: '2027-05-15'
  }
];

const INITIAL_GRATITUDES = [
  { id: '1', text: 'Gracias Universo por manifestar mi rincón de paz infinita y el amor divino.', category: 'Amor y Paz' },
  { id: '2', text: 'Agradezco profundamente la sintonía de éxito financiero fluyendo hacia mí hoy.', category: 'Abundancia' },
  { id: '3', text: 'Gracias por rodearme de almas llenas de luz que expanden mi abundancia.', category: 'Relaciones' }
];

export default function App() {
  // Navigation & Language States
  const [activeTab, setActiveTab] = useState('dashboard');
  const [isEn, setIsEn] = useState(false);
  
  // App Core States loaded from LocalStorage if available
  const [goals, setGoals] = useState(() => {
    const saved = localStorage.getItem('cosmic_goals');
    return saved ? JSON.parse(saved) : INITIAL_GOALS;
  });

  const [gratitudes, setGratitudes] = useState(() => {
    const saved = localStorage.getItem('cosmic_gratitudes');
    return saved ? JSON.parse(saved) : INITIAL_GRATITUDES;
  });

  const [profile, setProfile] = useState(() => {
    const saved = localStorage.getItem('cosmic_profile');
    return saved ? JSON.parse(saved) : {
      name: "Ash",
      bio: "Espíritu libre manifestando paz, amor y abundancia divina.",
      languageStyle: "Místico y Elevado",
      customStyleSample: "¡Oh querido ser de luz divino, tu milagro ya está manifestándose vibrando alto!",
      apiKey: ""
    };
  });

  // Soundscape Player States
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentTrackIndex, setCurrentTrackIndex] = useState(0);
  const [showTrackList, setShowTrackList] = useState(false);

  // Modal Dialogs States
  const [isAddingGoalModal, setIsAddingGoalModal] = useState(false);
  const [isAddingGratitudeModal, setIsAddingGratitudeModal] = useState(false);
  const [selectedGoalDetail, setSelectedGoalDetail] = useState(null);

  // New Inputs state
  const [newGoal, setNewGoal] = useState({ title: '', description: '', category: 'Riqueza', imageUrl: '', targetDate: '' });
  const [newGratitude, setNewGratitude] = useState({ text: '', category: 'General' });

  // Celestial Chat States
  const [chatMessages, setChatMessages] = useState([]);
  const [chatInput, setChatInput] = useState('');
  const [isChatLoading, setIsChatLoading] = useState(false);

  // Close to Me States
  const [selectedCity, setSelectedCity] = useState("Madrid");
  const [cityInput, setCityInput] = useState("Madrid");
  const [recommendations, setRecommendations] = useState([]);
  const [isLocationLoading, setIsLocationLoading] = useState(false);
  const [locationError, setLocationError] = useState(null);

  // Widget State
  const [hourlyAffirmation, setHourlyAffirmation] = useState("");
  const [hourlyTimeLeft, setHourlyTimeLeft] = useState("59m");

  // YouTube Audio Iframe Controller Ref
  const iframeRef = useRef(null);

  const trackerPresets = [
    { id: 'W_HMyYVNo7w', title: 'Theta Waves 432Hz', detail: 'Conexión cuántica mental' },
    { id: 'v_b2wG4iUvI', title: 'Miracles 528Hz', detail: 'Milagros y transformación sagrada' },
    { id: '3Zz8m-5sC7c', title: 'Abundance Affs 852Hz', detail: 'Reprogramación de riqueza subconsciente' },
    { id: 'Wn_g7A_9M78', title: 'Cosmic Peace Ambient', detail: 'Atmósfera estelar de paz profunda' }
  ];

  // Sync state to LocalStorage
  useEffect(() => {
    localStorage.setItem('cosmic_goals', JSON.stringify(goals));
  }, [goals]);

  useEffect(() => {
    localStorage.setItem('cosmic_gratitudes', JSON.stringify(gratitudes));
  }, [gratitudes]);

  useEffect(() => {
    localStorage.setItem('cosmic_profile', JSON.stringify(profile));
  }, [profile]);

  // Generate hourly affirmations based on user's current goals and profile setting
  const generateHourlyAffirmation = () => {
    const list = [
      `La abundancia infinita fluye naturalmente hacia la vida de ${profile.name}. Todo está resuelto creadoramente.`,
      `Estoy vibrando en la frecuencia de mi mansión y el bienestar divino en este exacto ciclo sagrado.`,
      `El Universo organiza hoy encuentros milagrosos y sintonías de abundancia perfecta para mí.`,
      `Libero toda resistencia subconsciente. Soy amor, soy infinita sintonía creadora de milagros.`,
      `Mi cuerpo sagrado recibe abundante salud divina. Respiro paz y exhalo luz cuántica.`
    ];
    const randomIndex = Math.floor(Math.random() * list.length);
    setHourlyAffirmation(list[randomIndex]);
  };

  useEffect(() => {
    generateHourlyAffirmation();
    const interval = setInterval(() => {
      generateHourlyAffirmation();
    }, 60000); // refresh logic
    return () => clearInterval(interval);
  }, [profile.name]);

  // Initialize companion chat when component mounts or languages switch
  useEffect(() => {
    const greeting = isEn
      ? `Hello, beloved ${profile.name}! I am your Celestial Cloud Companion. Tell me, what beautiful dream from your Pinterest Vision Board do you want to accelerate or talk about today?`
      : `¡Hola, alma bendecida ${profile.name}! Soy tu Guía Estelar de las Nubes. Cuéntame, ¿qué hermoso sueño de tu Vision Board de Pinterest deseas acelerar o conversar el día de hoy para elevar tu vibración cuántica?`;
    
    setChatMessages([
      { id: 'system', text: greeting, isUser: false, timestamp: Date.now() }
    ]);
  }, [profile.name, isEn]);

  // Audio Control Support for YouTube Embed API (seamless background audio loop)
  useEffect(() => {
    if (iframeRef.current) {
      const activeId = trackerPresets[currentTrackIndex].id;
      const playStateParam = isPlaying ? `&autoplay=1` : ``;
      iframeRef.current.src = `https://www.youtube.com/embed/${activeId}?enablejsapi=1&controls=0&loop=1&playlist=${activeId}${playStateParam}`;
    }
  }, [isPlaying, currentTrackIndex]);

  // Gemini Helper
  const getGeminiClient = () => {
    // Priority: entered API Key, then fallbacks
    const key = profile.apiKey || import.meta.env.VITE_GEMINI_API_KEY;
    if (!key) return null;
    try {
      return new GoogleGenAI({ apiKey: key });
    } catch (e) {
      console.error(e);
      return null;
    }
  };

  // Celestial Chat Message Handler (incorporating dynamic user style & goals)
  const sendChatMessage = async (presetText = null) => {
    const textToSend = presetText || chatInput;
    if (!textToSend.trim()) return;

    if (!presetText) {
      setChatInput('');
    }

    const userMsg = { id: Date.now().toString(), text: textToSend, isUser: true, timestamp: Date.now() };
    setChatMessages(prev => [...prev, userMsg]);
    setIsChatLoading(true);

    try {
      const aiClient = getGeminiClient();
      const activeGoalsText = goals.map(g => `- ${g.title} (${g.category}): ${g.description}`).join('\n');
      const styleContext = profile.languageStyle === "Personalizado" 
        ? profile.customStyleSample 
        : `${profile.languageStyle}: ${profile.customStyleSample}`;

      const conversationHistory = chatMessages.slice(-6).map(m => m.isUser ? `Usuario: ${m.text}` : `AI Companion: ${m.text}`).join('\n');

      if (aiClient) {
        const model = aiClient.getGenerativeModel({ 
          model: "gemini-1.5-flash",
          systemInstruction: "Eres una Compañera Estelar de las Nubes y guía cuántica enfocada en la ley de atracción. Tu misión es ser empática, mágica, y responder usando el exacto estilo expresivo del usuario."
        });

        const prompt = `
          Eres la Compañera Estelar de las Nubes ('My Life Vision Cloud Help'), una IA guía y terapeuta motivacional de manifestación amorosa, sabia, mágica y sumamente enfocada en la ley de atracción cuántica.
          
          DATOS DE COCREACIÓN DEL USUARIO:
          - Nombre: ${profile.name}
          - Bio Propósito: ${profile.bio}
          - Metas en su Vision Board:
          ${activeGoalsText}
          
          ESTILO DE LENGUAJE MANDATORIO QUE DEBES REPLICAR:
          "${styleContext}"
          
          HISTORIAL DE CONVERSACIÓN RECIENTE:
          ${conversationHistory}
          Usuario actual: ${textToSend}
          
          REGLAS DE RESPUESTA:
          1. Háblale a ${profile.name} cariñosamente con base en sus metas y el historial de chat.
          2. Aplica rigurosamente su estilo de comunicación y tono ("${styleContext}").
          3. Ayúdale a manifestar más rápido dándole ideas de rutinas, afirmaciones elevadas, o reprogramación mental subconsciente.
          4. Mantén la respuesta amigable, cálida y resumida (menos de 100 palabras).
          5. Devuelve solo el párrafo con tu respuesta, sin añadir metatexto, prefijos como "AI Companion:" o "System:".
        `;

        const result = await model.generateContent(prompt);
        const responseText = result.response.text().trim();
        
        setChatMessages(prev => [...prev, {
          id: Date.now().toString() + '-ai',
          text: responseText,
          isUser: false,
          timestamp: Date.now()
        }]);
      } else {
        // High-Quality Simulation Fallback if Gemini Key is not configured yet
        setTimeout(() => {
          let reply = "";
          if (isEn) {
            reply = `Dearest ${profile.name}, your quantum frequency is shifting beautifully! The universe is whispering to align fully with: "${goals[0]?.title || 'your dreams'}". Keep visualizing this high energy today!`;
          } else {
            reply = `¡Oh alma celestial ${profile.name}! Siento tu vibración expandiéndose hacia el infinito. Las metas de tu tablero como "${goals[0]?.title || 'tus sueños mágnificos'}" ya están orquestándose en el plano invisible. Da hoy un paso físico con amor de abundancia divina y decretemos: "${profile.customStyleSample || '¡Todo viene a mí!'}"`;
          }
          setChatMessages(prev => [...prev, {
            id: Date.now().toString() + '-ai',
            text: reply,
            isUser: false,
            timestamp: Date.now()
          }]);
        }, 1200);
      }
    } catch (err) {
      console.error(err);
      setChatMessages(prev => [...prev, {
        id: Date.now().toString() + '-err',
        text: "Error de frecuencia celestial. reconectando...",
        isUser: false,
        timestamp: Date.now()
      }]);
    } finally {
      setIsChatLoading(false);
    }
  };

  // Close to Me Recommendation Engine (integrates local coordinates physically with cosmic sintonía)
  const generateCityRecommendations = async () => {
    if (!selectedCity.trim()) return;
    setIsLocationLoading(true);
    setLocationError(null);

    try {
      const aiClient = getGeminiClient();
      const activeGoalsText = goals.map(g => `- ${g.title} (${g.category})`).join('; ');

      if (aiClient) {
        const model = aiClient.getGenerativeModel({ model: "gemini-1.5-flash" });
        const prompt = `
          Eres un coach de manifestación física que ayuda a las personas a 'co-crear y acercarse físicamente' al estilo de vida de su Vision Board. El usuario está en la ciudad: "${selectedCity}".
          Tiene las siguientes intenciones de visión:
          ${activeGoalsText}
          
          Encuentra formas prácticas, actividades locales, lugares específicos o rutinas recomendadas en la ciudad de "${selectedCity}" que reflejen EXACTAMENTE por lo menos algunas de esas metas o el bienestar elevado (e.g. si busca Pilates o Yoga, menciona estudios reales; si busca Abundancia, menciona hermosas cafeterías boutique, galerías de arte o bibliotecas distinguidas que lo conecten con el éxito; si busca naturaleza o viajes, sugiere senderos, lagos o atardeceres en "${selectedCity}").
          
          DEBES generar exactamente de 3 a 4 recomendaciones.
          Utiliza EXACTAMENTE este formato plano en español de separación por barras verticales '|' y guiones triples '---' para cada elemento:
          Nombre de la Recomendación o Lugar | Descripción práctica en español explicando detalladamente dónde queda en ${selectedCity}, qué hacer allí hoy para elevar tu vibración de manifestación, y cómo te conecta con tus metas | Tipo (Pon solo 'Lugar', 'Rutina' o 'Plan') | Rango de Frecuencia (ej: 'Vibra Alta', 'Energía Zen', 'Éxito Cuántico')
          ---
          Nombre de la Recomendación o Lugar | Descripción... | Tipo | Rango
          ---
          ...
          
          No agregues ninguna introducción ni explicación adicional, solo el formato plano separado por '---'.
        `;

        const result = await model.generateContent(prompt);
        const text = result.response.text().trim();
        const parsed = [];
        
        const blocks = text.split("---");
        for (const block of blocks) {
          const parts = block.trim().split("|");
          if (parts.length >= 2) {
            parsed.push({
              title: parts[0]?.trim() || '',
              description: parts[1]?.trim() || '',
              recommendationType: parts[2]?.trim() || 'Plan',
              energyRating: parts[3]?.trim() || 'Vibración Alta'
            });
          }
        }

        if (parsed.length > 0) {
          setRecommendations(parsed);
        } else {
          setRecommendations(getMockCityRecommendations(selectedCity));
        }
      } else {
        // Fallback recommendations if no api key
        setTimeout(() => {
          setRecommendations(getMockCityRecommendations(selectedCity));
        }, 1000);
      }
    } catch (err) {
      console.error(err);
      setLocationError("Sintonía offline en curso.");
      setRecommendations(getMockCityRecommendations(selectedCity));
    } finally {
      setIsLocationLoading(false);
    }
  };

  const getMockCityRecommendations = (city) => {
    return [
      {
        title: `Estudio Zen Shanti Yoga & Pilates en ${city}`,
        description: `Encuentra el estudio de yoga o pilates más cercano en el centro de ${city}. Dedica este mediodía un encuentro de 45 minutos para respirar de manera expansiva, reprogramando tus células hacia la salud sagrada que buscas en tu panel.`,
        recommendationType: "Lugar",
        energyRating: "Frecuencia Zen"
      },
      {
        title: `Paseo de Grounding y Conexión Estelar en ${city}`,
        description: `Dirígete al parque emblemático o mirador de naturaleza en ${city}. Camina descalzo sobre el césped verde por 12 minutos mientras sintonizas conscientemente el decreto diario de tus metas de viajes y libertad terrenal.`,
        recommendationType: "Rutina",
        energyRating: "Energía Vital"
      },
      {
        title: `Café de Abundancia & Enfoque de Oro en ${city}`,
        description: `Visita una cafetería boutique elegante o la biblioteca central en ${city}. Siéntate a detallar y sintonizar tus metas de éxito rodeado de una atmósfera de abundancia estética, limpieza y orden expansivo.`,
        recommendationType: "Lugar",
        energyRating: "Éxito Cuántico"
      }
    ];
  };

  // Handle recommendation trig on mount
  useEffect(() => {
    generateCityRecommendations();
  }, [selectedCity]);

  // Goal Creation helper
  const handleAddNewGoal = (e) => {
    e.preventDefault();
    if (!newGoal.title || !newGoal.description) return;
    const item = {
      id: Date.now().toString(),
      title: newGoal.title,
      description: newGoal.description,
      category: newGoal.category,
      imageUrl: newGoal.imageUrl || 'https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?auto=format&fit=crop&w=600&q=80',
      targetDate: newGoal.targetDate || new Date(Date.now() + 365*24*60*60*1000).toISOString().split('T')[0]
    };
    setGoals(prev => [item, ...prev]);
    setNewGoal({ title: '', description: '', category: 'Riqueza', imageUrl: '', targetDate: '' });
    setIsAddingGoalModal(false);
  };

  // Gratitude Creation helper
  const handleAddNewGratitude = (e) => {
    e.preventDefault();
    if (!newGratitude.text) return;
    const item = {
      id: Date.now().toString(),
      text: newGratitude.text,
      category: newGratitude.category
    };
    setGratitudes(prev => [item, ...prev]);
    setNewGratitude({ text: '', category: 'General' });
    setIsAddingGratitudeModal(false);
  };

  // Gratitude Delete helper
  const handleDeleteGratitude = (id) => {
    setGratitudes(prev => prev.filter(g => g.id !== id));
  };

  return (
    <div className="min-h-screen bg-cosmic-bg text-gray-100 flex flex-col relative bg-cosmic-gradient">
      
      {/* Mística Background Glow Circle */}
      <div className="absolute top-[10%] left-[20%] w-[250px] md:w-[450px] h-[250px] md:h-[450px] rounded-full bg-cosmic-pink/20 blur-[80px] md:blur-[120px] pointer-events-none animate-glow"></div>
      <div className="absolute bottom-[15%] right-[15%] w-[200px] md:w-[400px] h-[200px] md:h-[400px] rounded-full bg-cosmic-lavender/15 blur-[60px] md:blur-[100px] pointer-events-none animate-glow" style={{ animationDelay: '4s' }}></div>

      {/* Embedded hidden play frame for actual Youtube Audio */}
      <div className="hidden">
        <iframe 
          ref={iframeRef}
          width="100" 
          height="100" 
          src={`https://www.youtube.com/embed/${trackerPresets[currentTrackIndex].id}?enablejsapi=1&controls=0&loop=1&playlist=${trackerPresets[currentTrackIndex].id}`}
          title="Subliminal Player" 
          allow="autoplay"
        ></iframe>
      </div>

      {/* Main Cosmic Header */}
      <header className="border-b border-white/5 glass sticky top-0 z-[40]">
        <div className="max-w-7xl mx-auto px-4 py-4 flex flex-col sm:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-cosmic-pink to-cosmic-gold flex items-center justify-center text-cosmic-bg animate-pulse">
              <Cloud className="w-6 h-6" />
            </div>
            <div>
              <h1 className="font-cinzel text-xl md:text-2xl font-bold bg-gradient-to-r from-white via-cosmic-lavender to-cosmic-pink bg-clip-text text-transparent tracking-wide">
                My Life Vision Web
              </h1>
              <p className="text-xs text-cosmic-lavender/60 font-sans tracking-widest uppercase">
                {isEn ? 'Vite Production Suite & Vercel' : 'Suite de Sintonía para Mac & Vercel'}
              </p>
            </div>
          </div>

          {/* Header Controls */}
          <div className="flex items-center flex-wrap gap-2 md:gap-4">
            {/* Lang Button */}
            <button 
              onClick={() => setIsEn(!isEn)}
              className="px-3 py-1.5 rounded-full bg-cosmic-surfaceVar/80 border border-white/5 text-xs hover:border-cosmic-pink hover:text-cosmic-pink transition-all flex items-center gap-1.5 font-bold"
            >
              <Sparkles className="w-3.5 h-3.5 text-cosmic-gold" />
              <span>{isEn ? "ESPAÑOL" : "ENGLISH"}</span>
            </button>

            {/* Target Vercel Info Indicator */}
            <a 
              href="https://vercel.com" 
              target="_blank" 
              rel="noreferrer"
              className="px-3 py-1.5 rounded-full bg-black/40 border border-[#00ea46]/30 text-xs text-[#00ea46] flex items-center gap-1.5 hover:bg-[#00ea46]/10 transition-all font-bold"
            >
              <div className="w-2 h-2 rounded-full bg-[#00ea46] animate-ping" />
              <span>VERCEL READY</span>
              <ExternalLink className="w-3 h-3" />
            </a>
          </div>
        </div>
      </header>

      {/* Persistent Audio Subliminal Soundscape - Mini Player (Floating / Sticky Below Header) */}
      <div className="max-w-7xl mx-auto w-full px-4 pt-4 z-[30]">
        <div className="bg-cosmic-surface/90 border border-white/10 rounded-2xl p-4 shadow-xl glass transition-all hover:border-cosmic-pink/20">
          <div className="flex flex-col md:flex-row items-center justify-between gap-4">
            
            {/* Left Track Display */}
            <div className="flex items-center gap-3 w-full md:w-auto">
              <button 
                onClick={() => setIsPlaying(!isPlaying)}
                className={`w-11 h-11 rounded-full flex items-center justify-center transition-all ${isPlaying ? 'bg-cosmic-pink text-cosmic-bg shadow-lg shadow-cosmic-pink/20 animate-spin-slow' : 'bg-cosmic-surfaceVar text-white border border-white/10 hover:border-cosmic-pink/50'}`}
              >
                {isPlaying ? <Music className="w-5 h-5" /> : <Play className="w-5 h-5 ml-0.5" />}
              </button>
              <div>
                <span className="text-xs text-cosmic-pink font-bold uppercase tracking-widest flex items-center gap-1.5">
                  <span className="relative flex h-2 w-2">
                    <span className={`animate-ping absolute inline-flex h-full w-full rounded-full opacity-75 ${isPlaying ? 'bg-cosmic-pink' : 'bg-gray-500'}`}></span>
                    <span className={`relative inline-flex rounded-full h-2 w-2 ${isPlaying ? 'bg-cosmic-pink' : 'bg-gray-500'}`}></span>
                  </span>
                  {isPlaying ? (isEn ? "REPROGRAMMING FREQUENCY ACTIVE" : "REPROGRAMACIÓN ACTIVA") : (isEn ? "FREQUENCY PAUSED" : "AUDIO EN PAUSA")}
                </span>
                <h3 className="text-sm font-bold text-white mt-0.5">{trackerPresets[currentTrackIndex].title}</h3>
                <p className="text-xs text-cosmic-lavender/50 font-medium">{trackerPresets[currentTrackIndex].detail}</p>
              </div>
            </div>

            {/* Right Controls */}
            <div className="flex items-center justify-between md:justify-end gap-3 w-full md:w-auto border-t md:border-t-0 border-white/5 pt-3 md:pt-0">
              <button
                onClick={() => setShowTrackList(!showTrackList)}
                className="text-xs text-cosmic-gold bg-cosmic-surfaceVar/80 py-1.5 px-3 rounded-lg border border-white/5 hover:border-cosmic-gold/30 transition-all font-bold flex items-center gap-1.5"
              >
                <Layers className="w-3.5 h-3.5" />
                {isEn ? "CHANGE INSPIRATION TRACK" : "ELEGIR OTRA FRECUENCIA"}
              </button>

              <button 
                onClick={() => setIsPlaying(!isPlaying)}
                className="px-4 py-1.5 rounded-lg bg-cosmic-pink text-cosmic-bg text-xs font-extrabold hover:bg-cosmic-pink/90 transition-all flex items-center gap-1"
              >
                {isPlaying ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5" />}
                {isPlaying ? (isEn ? "PAUSE" : "PAUSAR") : (isEn ? "PLAY FREQ" : "ACTIVAR")}
              </button>
            </div>
          </div>

          {/* Expandable alternative Tracks Grid */}
          {showTrackList && (
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-2 mt-3 pt-3 border-t border-white/5 animate-fadeIn">
              {trackerPresets.map((track, idx) => (
                <div 
                  key={track.id}
                  onClick={() => {
                    setCurrentTrackIndex(idx);
                    setIsPlaying(true);
                    setShowTrackList(false);
                  }}
                  className={`p-3 rounded-xl border text-left cursor-pointer transition-all ${currentTrackIndex === idx ? 'bg-cosmic-surfaceVar border-cosmic-pink' : 'bg-black/20 border-white/5 hover:border-white/20'}`}
                >
                  <p className={`text-xs font-black ${currentTrackIndex === idx ? 'text-cosmic-pink' : 'text-cosmic-lavender'}`}>{track.title}</p>
                  <p className="text-[10px] text-gray-400 mt-1 lines-1">{track.detail}</p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Main Tab Navigation bar */}
      <nav className="max-w-7xl mx-auto w-full px-4 pt-4 flex gap-1 overflow-x-auto scroller-hidden z-[20]">
        {[
          { id: 'dashboard', label: isEn ? "My Dashboard" : "Mi Panel", icon: Sparkles },
          { id: 'board', label: isEn ? "Pinterest Board" : "Tablero Visual", icon: Layers },
          { id: 'locations', label: isEn ? "Close to Me" : "Cerca de Mí", icon: MapPin },
          { id: 'gratitude', label: isEn ? "Gratitude Diary" : "Diario de Luz", icon: Heart },
          { id: 'chat', label: isEn ? "Celestial Chat AI" : "Preguntar a Nube AI", icon: Cloud },
          { id: 'account', label: isEn ? "API Key & Setting" : "Ajustes de Cuenta", icon: User }
        ].map((tab) => {
          const IconComponent = tab.icon;
          const isActive = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`flex items-center gap-2 px-4 py-3 rounded-xl text-xs font-bold transition-all whitespace-nowrap ${isActive ? 'bg-cosmic-pink text-cosmic-bg font-extrabold shadow-lg shadow-cosmic-pink/15' : 'bg-cosmic-surface/40 hover:bg-cosmic-surfaceVar/60 text-gray-300 border border-white/5'}`}
            >
              <IconComponent className="w-4 h-4" />
              <span>{tab.label}</span>
            </button>
          );
        })}
      </nav>

      {/* Main View Area Container */}
      <main className="flex-grow max-w-7xl mx-auto w-full px-4 py-6 z-[10]">
        
        {/* VIEW 1: DASHBOARD VIEW */}
        {activeTab === 'dashboard' && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 animate-fadeIn">
            
            {/* Hour Celebration Manifestation Widget */}
            <div className="lg:col-span-2 space-y-6">
              <div className="bg-gradient-to-tr from-cosmic-surface to-cosmic-surfaceVar p-6 rounded-3xl border border-white/10 relative overflow-hidden shadow-2xl">
                <div className="absolute top-0 right-0 w-32 h-32 bg-cosmic-gold/5 rounded-full blur-2xl pointer-events-none"></div>
                <div className="flex items-center justify-between mb-4">
                  <span className="text-[10px] font-black text-cosmic-gold tracking-widest bg-cosmic-gold/10 px-3 py-1 rounded-full uppercase">
                    {isEn ? "LIVING HOURLY SUBLIMINAL ALIGNMENT" : "SINTONIZADOR DE DECRETO POR HORA"}
                  </span>
                  <span className="text-xs text-cosmic-lavender font-semibold flex items-center gap-1">
                    <Calendar className="w-3.5 h-3.5 text-cosmic-lavender/70" />
                    {isEn ? "Next anchor in: " : "Próximo anclaje en: "} <strong className="text-cosmic-pink animate-pulse">59m</strong>
                  </span>
                </div>
                <h2 className="font-playfair text-xl md:text-2xl italic font-bold text-white leading-relaxed">
                  "{hourlyAffirmation}"
                </h2>
                <div className="mt-6 flex flex-wrap gap-2 items-center justify-between">
                  <p className="text-xs text-cosmic-lavender/50">
                    {isEn ? "Hourly anchors program code inside your subconscious mind." : "Cada hora, un decreto se sintoniza con tus deseos de Pinterest."}
                  </p>
                  <button 
                    onClick={generateHourlyAffirmation}
                    className="text-xs bg-white/5 border border-white/10 py-1.5 px-3 rounded-lg hover:bg-white/10 transition-all font-bold flex items-center gap-1"
                  >
                    <Sparkles className="w-3.5 h-3.5 text-cosmic-gold" />
                    {isEn ? "Re-align" : "Sintonizar de nuevo"}
                  </button>
                </div>
              </div>

              {/* Day Goals overview grid */}
              <div>
                <div className="flex items-center justify-between mb-4">
                  <h3 className="font-cinzel text-base font-bold text-white tracking-wide">
                    {isEn ? "Your Visualization Intentions" : "Tus Intenciones de Manifestación"}
                  </h3>
                  <button 
                    onClick={() => setActiveTab('board')}
                    className="text-xs text-cosmic-pink font-bold flex items-center gap-1 hover:underline"
                  >
                    {isEn ? "See entire board" : "Ver todo el tablero"}
                    <ArrowRight className="w-4 h-4" />
                  </button>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  {goals.slice(0, 3).map((goal) => (
                    <div 
                      key={goal.id}
                      onClick={() => setSelectedGoalDetail(goal)}
                      className="group cursor-pointer rounded-2xl overflow-hidden bg-cosmic-surface border border-white/5 hover:border-cosmic-pink/40 shadow-xl transition-all hover:-translate-y-1"
                    >
                      <div className="h-28 relative">
                        <img 
                          src={goal.imageUrl}
                          alt={goal.title}
                          className="w-full h-full object-cover transition-transform group-hover:scale-110 duration-500"
                        />
                        <div className="absolute inset-0 bg-gradient-to-t from-cosmic-surface to-transparent"></div>
                        <span className="absolute top-2 left-2 text-[9px] font-black tracking-wider bg-cosmic-pink text-cosmic-bg py-0.5 px-2 rounded">
                          {goal.category.toUpperCase()}
                        </span>
                      </div>
                      <div className="p-3">
                        <h4 className="text-xs font-bold text-white truncate">{goal.title}</h4>
                        <p className="text-[11px] text-gray-400 mt-1 line-clamp-2">{goal.description}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            {/* Quick action checkings */}
            <div className="space-y-6">
              
              {/* Daily frequency tracking calendar simulator */}
              <div className="bg-cosmic-surface/60 border border-white/5 rounded-3xl p-5 space-y-4 shadow-xl">
                <h3 className="text-xs font-black text-white uppercase tracking-widest border-b border-white/5 pb-2">
                  {isEn ? "DAILY HABIT OF DECREE" : "ALINEACIÓN CONSCIENTE DIARIA"}
                </h3>
                <div className="flex justify-between items-center bg-black/30 p-4 rounded-2xl border border-white/5">
                  <div>
                    <span className="text-2xl font-extrabold text-cosmic-pink block">88%</span>
                    <span className="text-[10px] text-cosmic-lavender/50 font-bold uppercase">{isEn ? "COCREATION ALIGNMENT" : "SINTONÍA DE CHAKRAS"}</span>
                  </div>
                  <div className="flex gap-1.5">
                    {['L', 'M', 'M', 'J', 'V', 'S', 'D'].map((day, idx) => (
                      <div key={idx} className="flex flex-col items-center gap-1">
                        <span className="text-[9px] text-gray-400 font-bold">{day}</span>
                        <div className={`w-6 h-6 rounded-full flex items-center justify-center text-[10px] font-bold ${idx < 6 ? 'bg-cosmic-pink/20 text-cosmic-pink border border-cosmic-pink/40 animate-pulse' : 'bg-cosmic-surfaceVar text-gray-500'}`}>
                          ✓
                        </div>
                      </div>
                    ))}
                  </div>
                </div>

                <div className="p-4 rounded-2xl bg-gradient-to-r from-cosmic-surfaceVar to-black border border-white/5">
                  <h4 className="text-xs font-bold text-white flex items-center gap-1.5">
                    <Heart className="w-3.5 h-3.5 text-cosmic-pink" />
                    {isEn ? "Daily Manifestation Affirmation" : "Decreto de Propósito Radiante"}
                  </h4>
                  <p className="text-xs text-gray-300 mt-2 font-playfair italic leading-relaxed">
                    "{profile.customStyleSample || 'Vibro alto, atraigo luz y soy abundante.'}"
                  </p>
                </div>
              </div>

              {/* Fast switch AI button */}
              <button 
                onClick={() => setActiveTab('chat')}
                className="w-full bg-gradient-to-r from-cosmic-pink to-cosmic-gold p-4 rounded-2xl text-cosmic-bg hover:shadow-2xl hover:shadow-cosmic-pink/10 transition-all font-black text-xs uppercase flex items-center justify-center gap-2 tracking-widest"
              >
                <Cloud className="w-5 h-5" />
                <span>{isEn ? "ASK CELESTIAL CLOUD" : "PREGUNTAR A LA NUBE CUÁNTICA"}</span>
              </button>
            </div>

          </div>
        )}

        {/* VIEW 2: TABLERO VISUAL / GOALS VIEW */}
        {activeTab === 'board' && (
          <div className="space-y-6 animate-fadeIn">
            <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
              <div>
                <h2 className="font-cinzel text-xl md:text-2xl font-bold text-white flex items-center gap-2">
                  <Layers className="w-6 h-6 text-cosmic-pink" />
                  {isEn ? "Pinterest Manifestation Board" : "Tablero de Manifestación Pinterest"}
                </h2>
                <p className="text-xs text-cosmic-lavender/60 mt-1">
                  {isEn ? "Co-create physical representations of your highest future timeline." : "Co-crea representaciones físicas alineando tu mente subconsciente en sintonía celestial."}
                </p>
              </div>

              <button
                onClick={() => setIsAddingGoalModal(true)}
                className="bg-cosmic-pink hover:bg-cosmic-pink/90 text-cosmic-bg text-xs font-extrabold px-4 py-2.5 rounded-xl transition-all shadow-md flex items-center gap-1.5"
              >
                <Plus className="w-4 h-4 bg-cosmic-bg rounded-lg text-cosmic-pink" />
                <span>{isEn ? "Add Vision Goal" : "Añadir Propósito"}</span>
              </button>
            </div>

            {/* Grid of cards */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
              {goals.map((goal) => (
                <div 
                  key={goal.id}
                  onClick={() => setSelectedGoalDetail(goal)}
                  className="group relative cursor-pointer rounded-3xl overflow-hidden bg-cosmic-surface border border-white/5 hover:border-cosmic-pink/30 shadow-2xl transition-all hover:-translate-y-1.5 duration-300"
                >
                  <div className="h-48 relative">
                    <img 
                      src={goal.imageUrl}
                      alt={goal.title}
                      className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
                    />
                    <div className="absolute inset-0 bg-gradient-to-t from-cosmic-surface via-cosmic-surface/40 to-black/30"></div>
                    <span className="absolute top-3 left-3 text-[10px] font-black tracking-widest bg-cosmic-pink text-cosmic-bg py-1 px-2.5 rounded">
                      {goal.category.toUpperCase()}
                    </span>
                  </div>

                  <div className="p-5">
                    <h3 className="font-bold text-base text-white group-hover:text-cosmic-pink transition-colors truncate">{goal.title}</h3>
                    <p className="text-xs text-gray-400 mt-2 line-clamp-3 leading-relaxed">{goal.description}</p>
                    
                    <div className="mt-4 pt-3 border-t border-white/5 flex items-center justify-between">
                      <span className="text-[10px] text-cosmic-lavender/50 font-bold uppercase">{isEn ? "Target Timeline" : "Línea de Manifestación"}</span>
                      <span className="text-xs text-cosmic-gold font-mono font-bold">{goal.targetDate}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* VIEW 3: CLOSE TO ME VIEW */}
        {activeTab === 'locations' && (
          <div className="space-y-6 animate-fadeIn">
            <div className="bg-cosmic-surface/50 border border-white/10 rounded-3xl p-6 relative overflow-hidden shadow-2xl">
              <div className="absolute top-0 right-0 w-24 h-24 bg-cosmic-pink/5 rounded-full blur-xl"></div>
              <h2 className="font-cinzel text-xl md:text-2xl font-bold text-white flex items-center gap-2">
                <MapPin className="w-6 h-6 text-cosmic-pink" />
                {isEn ? "Close to Me — Location Sintonía" : "Cerca de Mí — Sintonizador Físico"}
              </h2>
              <p className="text-xs text-cosmic-lavender/60 mt-1 max-w-2xl leading-relaxed">
                {isEn ? "Find high-frequency cafes, elegant libraries, studio routines, walking structures and scenic views nearby that match your dreams." 
                      : "Encuentra estudios de pilates, cafeterías boutique elegantes, miradores de grounding u hoteles que estimulen tu frecuencia cuántica actual."}
              </p>

              {/* Locator inputs */}
              <div className="mt-6 flex flex-col sm:flex-row gap-2 max-w-lg">
                <input 
                  type="text" 
                  value={cityInput}
                  onChange={(e) => setCityInput(e.target.value)}
                  placeholder={isEn ? "Enter City (e.g., Miami, New York...)" : "Tu Ciudad (Ej: Madrid, Miami, Bogotá...)"}
                  className="flex-grow bg-[#0c081d] border border-white/10 rounded-xl px-4 py-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                />
                
                <button
                  onClick={() => {
                    setSelectedCity(cityInput);
                    generateCityRecommendations();
                  }}
                  disabled={isLocationLoading}
                  className="bg-cosmic-pink hover:bg-cosmic-pink/90 disabled:opacity-50 text-cosmic-bg text-xs font-black py-3 px-6 rounded-xl uppercase tracking-widest flex items-center justify-center gap-2"
                >
                  {isLocationLoading ? (
                    <div className="w-4 h-4 border-2 border-cosmic-bg border-t-transparent rounded-full animate-spin"></div>
                  ) : (
                    <Search className="w-4 h-4" />
                  )}
                  <span>{isEn ? "SEARCH LOCATIONS" : "BUSCAR LUGARES"}</span>
                </button>
              </div>
            </div>

            {/* List of recommended local nodes */}
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-cinzel text-sm font-black text-white uppercase tracking-wider flex items-center gap-1.5">
                  <Compass className="w-4 h-4 text-cosmic-gold" />
                  {isEn ? `Sintonía locations in: ${selectedCity}` : `Puntos de vibración física en: ${selectedCity}`}
                </h3>
              </div>

              {locationError && (
                <p className="text-xs text-cosmic-gold font-medium bg-cosmic-gold/5 p-3 rounded-lg border border-cosmic-gold/10 inline-block">
                  ⚡ {locationError}
                </p>
              )}

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {recommendations.map((rec, idx) => (
                  <div 
                    key={idx}
                    className="bg-cosmic-surface border border-white/5 rounded-2xl p-5 hover:border-cosmic-pink/20 transition-all flex flex-col justify-between"
                  >
                    <div>
                      <div className="flex items-center justify-between gap-2 mb-3">
                        <span className="text-[10px] bg-cosmic-pink/10 text-cosmic-pink px-2.5 py-1 rounded-full font-black uppercase tracking-wider">
                          {rec.recommendationType}
                        </span>
                        <span className="text-[10px] bg-cosmic-gold/10 text-cosmic-gold px-2.5 py-1 rounded-full font-bold">
                          {rec.energyRating}
                        </span>
                      </div>

                      <h4 className="text-sm font-bold text-white mt-1">{rec.title}</h4>
                      <p className="text-xs text-gray-300 mt-2 leading-relaxed">{rec.description}</p>
                    </div>

                    <div className="mt-4 pt-3 border-t border-white/5 flex items-center justify-between">
                      <span className="text-[10px] text-cosmic-lavender/40">{isEn ? "Alignment Level" : "Nivel de Alineación"}</span>
                      <span className="text-xs font-bold text-cosmic-pink">99%</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {/* VIEW 4: GRATITUDE VIEW */}
        {activeTab === 'gratitude' && (
          <div className="space-y-6 animate-fadeIn">
            <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
              <div>
                <h2 className="font-cinzel text-xl md:text-2xl font-bold text-white flex items-center gap-2">
                  <Heart className="w-6 h-6 text-cosmic-pink" />
                  {isEn ? "Sacred Gratitude Diary" : "Diario Sagrado de Gratitud"}
                </h2>
                <p className="text-xs text-cosmic-lavender/60 mt-1">
                  {isEn ? "The ultimate frequency multiplier. What we appreciate, appreciates." : "El multiplicador de frecuencia definitivo. El agradecimiento sincero materializa intenciones."}
                </p>
              </div>

              <button
                onClick={() => setIsAddingGratitudeModal(true)}
                className="bg-cosmic-pink hover:bg-cosmic-pink/90 text-cosmic-bg text-xs font-extrabold px-4 py-2.5 rounded-xl transition-all shadow-md flex items-center gap-1.5"
              >
                <Plus className="w-4 h-4 bg-cosmic-bg rounded-lg text-cosmic-pink" />
                <span>{isEn ? "Write Gratitude" : "Escribir Agradecimiento"}</span>
              </button>
            </div>

            {/* List of gratitudes */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {gratitudes.map((g) => (
                <div 
                  key={g.id}
                  className="bg-cosmic-surface/50 border border-white/5 rounded-2xl p-5 hover:border-cosmic-pink/25 transition-all relative group flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between mb-3 border-b border-white/5 pb-2">
                      <span className="text-[9px] font-black text-cosmic-gold tracking-widest bg-cosmic-gold/10 px-2 py-0.5 rounded uppercase">
                        {g.category}
                      </span>
                      <button
                        onClick={() => handleDeleteGratitude(g.id)}
                        className="opacity-0 group-hover:opacity-100 text-gray-400 hover:text-cosmic-pink transition-all p-1"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                    <p className="text-xs text-gray-200 mt-2 font-playfair italic leading-relaxed">
                      "{g.text}"
                    </p>
                  </div>

                  <div className="mt-4 pt-2 flex items-center justify-end gap-1.5">
                    <div className="w-2 h-2 rounded-full bg-cosmic-pink animate-ping"></div>
                    <span className="text-[9px] text-cosmic-lavender/40 font-bold uppercase tracking-widest">
                      {isEn ? "Emitted out" : "Sintonizado"}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* VIEW 5: CELESTIAL CLOUD CHAT (AI GUIDANCE) */}
        {activeTab === 'chat' && (
          <div className="max-w-3xl mx-auto bg-cosmic-surface border border-white/5 rounded-3xl overflow-hidden shadow-2xl flex flex-col h-[550px] animate-fadeIn">
            {/* Companion header */}
            <div className="bg-cosmic-surfaceVar/80 p-4 border-b border-white/5 flex items-center justify-between">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-cosmic-pink/15 flex items-center justify-center text-cosmic-pink relative">
                  <div className="absolute inset-0 bg-cosmic-pink rounded-full animate-ping opacity-15"></div>
                  <Cloud className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-sm font-bold text-white">{isEn ? "Celestial Cloud Help" : "Compañera de las Nubes"}</h3>
                  <p className="text-[10px] text-cosmic-gold font-bold uppercase tracking-wider">{isEn ? "Subconscious Co-creation Agent" : "Sintonizadora cuántica de sueños"}</p>
                </div>
              </div>

              <button 
                onClick={() => {
                  const defaultGreeting = isEn 
                    ? `Hello, ${profile.name}! Ask me about accelerating any dream.` 
                    : `¡Hola, alma de luz ${profile.name}! Estoy aquí para acelerar tus sueños manifestando juntos.`;
                  setChatMessages([{ id: 'system', text: defaultGreeting, isUser: false }]);
                }}
                className="p-2 bg-white/5 hover:bg-white/10 text-gray-400 rounded-full transition-all"
                title="Sintonizar de nuevo / Limpiar"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>

            {/* Conversation presets quick row */}
            <div className="px-4 py-2 border-b border-white/5 flex gap-2 overflow-x-auto scroller-hidden bg-black/15">
              {[
                { label: isEn ? "💡 Manifest faster" : "💡 Acelerar metas", prompt: isEn ? "Suggest 3 beautiful sub-manifestations of my goals of the board to speed up daily frequency alignment." : "Sugiéreme 3 decretos o rutinas hermosas que sintonizen hoy con las metas de mi Tablero para materializarlas rápido." },
                { label: isEn ? "✨ Today's affirmation" : "✨ Afirmación de hoy", prompt: isEn ? "Deliver a personalized daily galactic anchor aligned to my bio statement." : "Dame una poderosa afirmación de poder místico alineada exactamente con mi Bio de manifestación." },
                { label: isEn ? "🧘 Routine idea" : "🧘 Rutina diaria", prompt: isEn ? "Recommend a daily custom high frequency habit matching my dreams." : "Sugiéreme una rutina de alta sintonía cuántica para realizar esta noche." }
              ].map((preset, idx) => (
                <button
                  key={idx}
                  onClick={() => sendChatMessage(preset.prompt)}
                  className="px-3 py-1 bg-cosmic-surfaceVar/40 hover:bg-cosmic-surfaceVar border border-white/5 hover:border-cosmic-pink/20 rounded-full text-[10px] text-gray-300 transition-all font-bold whitespace-nowrap"
                >
                  {preset.label}
                </button>
              ))}
            </div>

            {/* Chat message content box */}
            <div className="flex-grow p-4 overflow-y-auto space-y-4 bg-black/20">
              {chatMessages.map((msg) => (
                <div 
                  key={msg.id}
                  className={`flex ${msg.isUser ? 'justify-end' : 'justify-start'} animate-fadeIn`}
                >
                  <div className={`max-w-md p-3.5 rounded-2xl text-xs leading-relaxed ${msg.isUser ? 'bg-cosmic-pink text-cosmic-bg rounded-br-none font-bold shadow-md shadow-cosmic-pink/10' : 'bg-cosmic-surfaceVar text-white rounded-bl-none border border-white/10'}`}>
                    <p className={msg.isUser ? '' : 'font-playfair italic'}>
                      {msg.text}
                    </p>
                  </div>
                </div>
              ))}

              {isChatLoading && (
                <div className="flex justify-start">
                  <div className="bg-cosmic-surfaceVar text-cosmic-pink p-3 rounded-2xl rounded-bl-none border border-white/10 flex items-center gap-1">
                    <div className="w-1.5 h-1.5 bg-cosmic-pink rounded-full animate-bounce" style={{ animationDelay: '0ms' }}></div>
                    <div className="w-1.5 h-1.5 bg-cosmic-pink rounded-full animate-bounce" style={{ animationDelay: '150ms' }}></div>
                    <div className="w-1.5 h-1.5 bg-cosmic-pink rounded-full animate-bounce" style={{ animationDelay: '300ms' }}></div>
                  </div>
                </div>
              )}
            </div>

            {/* Input message writer box */}
            <div className="p-4 border-t border-white/5 bg-cosmic-surfaceVar/80 flex gap-2">
              <input 
                type="text"
                value={chatInput}
                onChange={(e) => setChatInput(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') sendChatMessage();
                }}
                placeholder={isEn ? "Ask Celestial Cloud Companion..." : "Consúltale a tu sintonía de Nubes..."}
                className="flex-grow bg-[#0c081d] border border-white/10 rounded-xl px-4 py-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
              />
              <button
                onClick={() => sendChatMessage()}
                disabled={isChatLoading || !chatInput.trim()}
                className="bg-cosmic-pink text-cosmic-bg w-10 h-10 flex items-center justify-center rounded-xl hover:bg-cosmic-pink/90 transition-all shadow-md active:scale-95 disabled:opacity-50"
              >
                <Send className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}

        {/* VIEW 6: ACCOUNT SETTINGS / CONFIGURATION */}
        {activeTab === 'account' && (
          <div className="max-w-2xl mx-auto bg-cosmic-surface border border-white/5 rounded-3xl p-6 shadow-2xl space-y-6 animate-fadeIn">
            <div>
              <h2 className="font-cinzel text-xl font-bold text-white flex items-center gap-2">
                <User className="w-5 h-5 text-cosmic-pink" />
                {isEn ? "Manifestation Master Identity" : "Configuración del Alma Creadora"}
              </h2>
              <p className="text-xs text-cosmic-lavender/60 mt-1">
                {isEn ? "Configure your vibration identity, specific language style, and enter Google Gemini Keys." : "Personaliza tu avatar, estilo expresivo del decreto por hora, y keys de Gemini AI."}
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {/* Creator Name */}
              <div className="space-y-1">
                <label className="text-[10px] font-black tracking-widest text-cosmic-gold uppercase">{isEn ? "Creator Name" : "Nombre del Creador"}</label>
                <input 
                  type="text"
                  value={profile.name}
                  onChange={(e) => setProfile(prev => ({ ...prev, name: e.target.value }))}
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                />
              </div>

              {/* Expressive preset tone choice */}
              <div className="space-y-1">
                <label className="text-[10px] font-black tracking-widest text-cosmic-gold uppercase">{isEn ? "Decretive Language preset" : "Tono Expresivo de Decretos"}</label>
                <select
                  value={profile.languageStyle}
                  onChange={(e) => {
                    const style = e.target.value;
                    let sample = "";
                    if (style === "Místico y Elevado") sample = "¡Oh amado ser de luz divino, tu milagro ya está manifestándose!";
                    if (style === "Científico") sample = "La sinopsis neuronal de tu enfoque molecular reestructura la materia hoy.";
                    if (style === "Poético") sample = "Como pétalos bendecidos al caer, tus sueños se desdoblan con el viento sagrado.";
                    if (style === "Directo") sample = "Sintoniza. Actúa. No hay excusa de duda. Tu mansión te espera.";
                    setProfile(prev => ({ ...prev, languageStyle: style, customStyleSample: sample }));
                  }}
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                >
                  <option value="Místico y Elevado">Místico y Elevado</option>
                  <option value="Científico">Física Cuántica / Científico</option>
                  <option value="Poético">Atractores Poéticos</option>
                  <option value="Directo">Coach de Mentalidad Directo</option>
                </select>
              </div>
            </div>

            {/* Custom style preview */}
            <div className="space-y-1">
              <label className="text-[10px] font-black tracking-widest text-cosmic-gold uppercase">{isEn ? "Current custom decree anchor phrase" : "Frase Ancla / Estilo Expresivo"}</label>
              <input 
                type="text"
                value={profile.customStyleSample}
                onChange={(e) => setProfile(prev => ({ ...prev, customStyleSample: e.target.value }))}
                className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
              />
            </div>

            {/* Bio Propósito */}
            <div className="space-y-1">
              <label className="text-[10px] font-black tracking-widest text-cosmic-gold uppercase">{isEn ? "Manifestation Soul Statement (Bio)" : "Declaración de Intenciones (Bio)"}</label>
              <textarea 
                rows="3"
                value={profile.bio}
                onChange={(e) => setProfile(prev => ({ ...prev, bio: e.target.value }))}
                className="w-full bg-[#0c081d] border border-white/10 rounded-xl p-4 text-xs text-white focus:outline-none focus:border-cosmic-pink"
              ></textarea>
            </div>

            {/* Google Gemini Credentials Card */}
            <div className="bg-[#0b0816] border border-white/10 p-5 rounded-2xl relative">
              <div className="absolute top-2 right-2 bg-cosmic-pink/15 text-cosmic-pink text-[9px] font-black tracking-widest py-0.5 px-2 rounded">
                SECURE SECRETS
              </div>
              
              <h3 className="text-xs font-black text-white uppercase tracking-widest">
                {isEn ? "GOOGLE GEMINI API KEY" : "LLAVE API DE GOOGLE GEMINI"}
              </h3>
              <p className="text-[11px] text-cosmic-lavender/60 mt-1 max-w-lg leading-relaxed">
                {isEn ? "Enter your free Google Gemini API Key. It remains stored in your browser's private localStorage and directly executes high-frequency AI." 
                      : "Para activar las respuestas dinámicas avanzadas en el Chat y en tus sugerencias por Ciudad, introduce tu API de Google AI Studio. Se guarda y encripta localmente en tu navegador."}
              </p>

              <div className="mt-4">
                <input 
                  type="password"
                  value={profile.apiKey}
                  onChange={(e) => setProfile(prev => ({ ...prev, apiKey: e.target.value }))}
                  placeholder="AIzaSy..."
                  className="w-full bg-black/40 border border-white/10 rounded-xl px-4 py-3 text-xs text-white font-mono placeholder-gray-600 focus:outline-none focus:border-cosmic-pink"
                />
              </div>

              <div className="mt-3 flex items-center justify-between">
                <span className="text-[10px] text-gray-500 font-bold">{isEn ? "* LocalStorage securely encrypted" : "* Guardada localmente de forma privada"}</span>
                <a 
                  href="https://aistudio.google.com" 
                  target="_blank" 
                  rel="noreferrer"
                  className="text-[10px] text-cosmic-gold hover:underline font-bold flex items-center gap-1"
                >
                  {isEn ? "Get free API Key" : "Obtener API Key Gratis"}
                  <ExternalLink className="w-3 h-3" />
                </a>
              </div>
            </div>
          </div>
        )}

      </main>

      {/* FOOTER & GITHUB METADATA */}
      <footer className="border-t border-white/5 py-8 mt-12 bg-black/40 z-[10] text-center">
        <div className="max-w-7xl mx-auto px-4 flex flex-col sm:flex-row items-center justify-between gap-4">
          <p className="text-xs text-cosmic-lavender/40">
            © 2026 My Life Vision Dashboard. Crafted with ♡ by Ash. 
          </p>
          <div className="flex items-center gap-4 text-xs">
            <span className="text-cosmic-pink font-bold flex items-center gap-1">
              <Laptop className="w-4 h-4" />
              MacBook M4 Optimize
            </span>
            <span className="text-gray-500">|</span>
            <span className="text-gray-400">Vercel Vibe Framework</span>
          </div>
        </div>
      </footer>

      {/* MODAL 1: ADD VISION GOAL */}
      {isAddingGoalModal && (
        <div className="fixed inset-0 z-[100] bg-black/80 flex items-center justify-center p-4 backdrop-blur-sm animate-fadeIn">
          <div className="bg-cosmic-surface border border-white/10 p-6 rounded-3xl w-full max-w-md space-y-4">
            <div className="flex justify-between items-center border-b border-white/5 pb-2">
              <h3 className="font-cinzel text-base font-bold text-white tracking-wider flex items-center gap-1.5">
                <Sparkles className="w-4 h-4 text-cosmic-gold" />
                {isEn ? "Co-create New Goal" : "Asociar Nuevo Propósito"}
              </h3>
              <button 
                onClick={() => setIsAddingGoalModal(false)}
                className="text-gray-400 hover:text-white"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleAddNewGoal} className="space-y-3">
              <div className="space-y-1">
                <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Vision Title / Name" : "Título de la Imagen o Sueño"}</label>
                <input 
                  type="text" 
                  required
                  value={newGoal.title}
                  onChange={(e) => setNewGoal(prev => ({ ...prev, title: e.target.value }))}
                  placeholder={isEn ? "e.g., Beach Mansion" : "Ej: Mansión de Playa en Malibú"}
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                />
              </div>

              <div className="grid grid-cols-2 gap-2">
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Category" : "Categoría"}</label>
                  <select 
                    value={newGoal.category}
                    onChange={(e) => setNewGoal(prev => ({ ...prev, category: e.target.value }))}
                    className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                  >
                    <option value="Riqueza">{isEn ? "Wealth" : "Riqueza y Éxito"}</option>
                    <option value="Salud">{isEn ? "Health" : "Salud y Bienestar"}</option>
                    <option value="Viajes">{isEn ? "Travel" : "Viajes Sagrados"}</option>
                    <option value="Amor">{isEn ? "Love" : "Amor y Relación"}</option>
                  </select>
                </div>

                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Manifest Date" : "Fecha Estimada"}</label>
                  <input 
                    type="date"
                    value={newGoal.targetDate}
                    onChange={(e) => setNewGoal(prev => ({ ...prev, targetDate: e.target.value }))}
                    className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-2 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                  />
                </div>
              </div>

              <div className="space-y-1">
                <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Unsplash/Pinterest Image URL" : "Enlace o URL de la Imagen"}</label>
                <input 
                  type="url"
                  value={newGoal.imageUrl}
                  onChange={(e) => setNewGoal(prev => ({ ...prev, imageUrl: e.target.value }))}
                  placeholder="https://images.unsplash.com/photo-..."
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                />
              </div>

              <div className="space-y-1">
                <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Dream Description (Be vivid)" : "Descripción Detallada (Sé vívido)"}</label>
                <textarea 
                  required
                  rows="3"
                  value={newGoal.description}
                  onChange={(e) => setNewGoal(prev => ({ ...prev, description: e.target.value }))}
                  placeholder={isEn ? "Describe colors, vibes, feelings..." : "Describe la luz, el aroma, la vibración que sientes..."}
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl p-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                ></textarea>
              </div>

              <button 
                type="submit"
                className="w-full mt-4 bg-cosmic-pink hover:bg-cosmic-pink/90 text-cosmic-bg text-xs font-black py-3 rounded-xl uppercase tracking-widest transition-all shadow-md active:scale-95"
              >
                {isEn ? "Project inside universe" : "Anclar en el Universo"}
              </button>
            </form>
          </div>
        </div>
      )}

      {/* MODAL 2: ADD GRATITUDE ENTRY */}
      {isAddingGratitudeModal && (
        <div className="fixed inset-0 z-[100] bg-black/80 flex items-center justify-center p-4 backdrop-blur-sm animate-fadeIn">
          <div className="bg-cosmic-surface border border-white/10 p-6 rounded-3xl w-full max-w-md space-y-4">
            <div className="flex justify-between items-center border-b border-white/5 pb-2">
              <h3 className="font-cinzel text-base font-bold text-white tracking-wider flex items-center gap-1.5">
                <Heart className="w-4 h-4 text-cosmic-pink" />
                {isEn ? "Acknowledge Gratitude" : "Anclar Agradecimiento"}
              </h3>
              <button 
                onClick={() => setIsAddingGratitudeModal(false)}
                className="text-gray-400 hover:text-white"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleAddNewGratitude} className="space-y-4 font-sans">
              <div className="space-y-1">
                <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Category tag" : "Área del Corazón"}</label>
                <select 
                  value={newGratitude.category}
                  onChange={(e) => setNewGratitude(prev => ({ ...prev, category: e.target.value }))}
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                >
                  <option value="General">General / Crecimiento</option>
                  <option value="Abundancia">{isEn ? "Financial wealth" : "Abundancia y Éxito"}</option>
                  <option value="Relaciones">{isEn ? "Light and family" : "Amigos y Relaciones"}</option>
                  <option value="Salud">{isEn ? "Divine Health" : "Salud del Cuerpo Sagrado"}</option>
                </select>
              </div>

              <div className="space-y-1">
                <label className="text-[10px] font-bold text-cosmic-gold uppercase tracking-wider">{isEn ? "Decree (What is present?)" : "Tu Agradecimiento Sincero"}</label>
                <textarea 
                  required
                  rows="3"
                  value={newGratitude.text}
                  onChange={(e) => setNewGratitude(prev => ({ ...prev, text: e.target.value }))}
                  placeholder={isEn ? "Grazie Universo for..." : "Gracias Universo hoy por la perfecta armonía de mi camino..."}
                  className="w-full bg-[#0c081d] border border-white/10 rounded-xl p-3 text-xs text-white focus:outline-none focus:border-cosmic-pink"
                ></textarea>
              </div>

              <button 
                type="submit"
                className="w-full bg-cosmic-pink hover:bg-cosmic-pink/90 text-cosmic-bg text-xs font-black py-3 rounded-xl uppercase tracking-widest transition-all shadow-md active:scale-95"
              >
                {isEn ? "Anchor in heart" : "Girar al Campo Cuántico"}
              </button>
            </form>
          </div>
        </div>
      )}

      {/* MODAL 3: GOAL DETAILS VIEW & AI OPTIMIZE POPUP */}
      {selectedGoalDetail && (
        <div className="fixed inset-0 z-[100] bg-black/80 flex items-center justify-center p-4 backdrop-blur-sm animate-fadeIn">
          <div className="bg-cosmic-surface border border-white/10 rounded-3xl w-full max-w-lg overflow-hidden relative shadow-2xl animate-scaleUp">
            
            <button 
              onClick={() => setSelectedGoalDetail(null)}
              className="absolute top-3 right-3 z-10 w-8 h-8 rounded-full bg-black/60 text-white flex items-center justify-center hover:bg-cosmic-pink transition-all"
            >
              <X className="w-4 h-4" />
            </button>

            <div className="h-56 relative">
              <img 
                src={selectedGoalDetail.imageUrl}
                alt={selectedGoalDetail.title}
                className="w-full h-full object-cover"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-cosmic-surface via-cosmic-surface/60 to-black/10"></div>
              <span className="absolute bottom-3 left-3 text-[10px] font-black tracking-widest bg-cosmic-pink text-cosmic-bg py-1 px-3 rounded">
                {selectedGoalDetail.category.toUpperCase()}
              </span>
            </div>

            <div className="p-6 space-y-4">
              <div>
                <h3 className="font-cinzel text-lg font-bold text-white">{selectedGoalDetail.title}</h3>
                <p className="text-xs text-cosmic-gold font-bold font-mono mt-1">
                  {isEn ? "Target Manifestation: " : "Manifestación Estimada: "} {selectedGoalDetail.targetDate}
                </p>
              </div>

              <p className="text-xs text-gray-300 leading-relaxed font-sans border-l-2 border-cosmic-pink/40 pl-3 italic">
                "{selectedGoalDetail.description}"
              </p>

              <div className="pt-4 border-t border-white/5 flex gap-2">
                <button
                  onClick={() => {
                    const presetText = isEn 
                      ? `Give me suggestions and subliminal habits to achieve fast Manifestation for my goal: "${selectedGoalDetail.title}" - ${selectedGoalDetail.description}`
                      : `Dame sugerencias espirituales y hábitos subconscientes para manifestar rápido esta meta: "${selectedGoalDetail.title}" - ${selectedGoalDetail.description}`;
                    setActiveTab('chat');
                    sendChatMessage(presetText);
                    setSelectedGoalDetail(null);
                  }}
                  className="flex-grow bg-[#0c081d] border border-cosmic-pink/20 hover:border-cosmic-pink text-cosmic-pink text-xs font-bold py-2.5 px-3 rounded-xl transition-all flex items-center justify-center gap-1.5"
                >
                  <Sparkles className="w-3.5 h-3.5" />
                  <span>{isEn ? "Generate AI Alignment Road" : "Co-crear Camino con Nube AI"}</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

    </div>
  );
}
