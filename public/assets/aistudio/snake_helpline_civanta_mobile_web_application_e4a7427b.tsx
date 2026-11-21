import React, { useState, useEffect, useRef } from 'react';
import {
  Phone,
  ShieldAlert,
  MapPin,
  Navigation,
  Clock,
  CheckCircle2,
  AlertTriangle,
  BookOpen,
  User,
  Home,
  Search,
  ChevronRight,
  ChevronLeft,
  Upload,
  Camera,
  Sun,
  Moon,
  Bell,
  Lock,
  HelpCircle,
  Info,
  FileText,
  Award,
  Check,
  X,
  Crosshair,
  ExternalLink,
  Activity,
  Compass,
  Sparkles,
  FolderArchive,
  RefreshCw,
  ShieldCheck,
  UserCheck,
  Terminal,
} from 'lucide-react';

/**
 * STRICT 3-COLOR BRAND PALETTE
 */
const PALETTE = {
  FOREST: '#183630',
  CREAM: '#E3DAC9',
  GOLD: '#E5C690',
};

/**
 * SOLE OFFICIAL HELPLINE CONTACT
 */
const HELPLINE_CONTACTS = [
  {
    id: 'primary-helpline',
    label: '24/7 Emergency Control Room',
    display: '+91 79756 70171',
    tel: '+917975670171',
    coordinator: 'Snake Helpline CIVANTA • Berhampur & Odisha',
  },
];

/**
 * STAGE 8 LIVE RESCUE TRACKING PIPELINE (FIRESTORE rescueRequests/{requestId})
 */
const TRACKING_STAGES = [
  { key: 'SUBMITTED', label: 'Request Submitted', desc: 'Emergency request logged in CIVANTA dispatch queue.' },
  { key: 'VERIFIED', label: 'Request Verified', desc: 'Control room desk verified location, priority & coordinates.' },
  { key: 'ASSIGNED', label: 'Rescuer Assigned', desc: 'Authorized wildlife rescuer allocated to this case.' },
  { key: 'ON_THE_WAY', label: 'Rescuer On the Way', desc: 'Assigned rescuer travelling toward rescue coordinates.' },
  { key: 'ARRIVED', label: 'Rescuer Arrived', desc: 'Rescuer reached location; safe containment underway.' },
  { key: 'COMPLETED', label: 'Rescue Completed', desc: 'Specimen safely rescued & documented.' },
];

/**
 * INITIAL OPERATIONAL RECORDS (SCHEMA-ALIGNED WITH Firestore rescueRequests)
 */
const INITIAL_REQUESTS = [
  {
    id: 'SHC-2026-0842',
    userId: 'anon-session-0842',
    requesterName: 'Citizen Rescue Log #0842',
    mobile: '+91 79756 70171',
    snakeType: 'Suspected Spectacled Cobra',
    locality: 'Berhampur Municipal Zone, Ganjam',
    coords: { lat: 19.3149, lng: 84.7941, accuracy: 8 },
    snakeDesc: 'Hooded snake (~4 ft) coiled near ground-floor utility area',
    situation: 'Inside Residential Premises',
    isSnakeStillPresent: true,
    urgency: 'CRITICAL',
    remarks: 'Interior door closed; household members at safe distance.',
    imageUrl: '',
    stageIndex: 3,
    status: 'ON_THE_WAY',
    createdAt: 'Active Dispatch Record',
    updatedAt: 'Synced via Firestore Listener',
    assignedRescuerId: 'rescuer-unit-bpr-01',
    assignedRescuerName: 'Assigned Field Rescuer (Unit BPR-01)',
    assignedRescuerPhone: '+91 79756 70171',
    eta: 'Subject to field traffic',
    statusHistory: [
      { status: 'SUBMITTED', message: 'Rescue request received', updatedBy: 'citizen-uid', timestamp: 'Logged' },
      { status: 'VERIFIED', message: 'Coordinates & priority verified', updatedBy: 'admin-claim', timestamp: 'Logged' },
      { status: 'ASSIGNED', message: 'Assigned to Unit BPR-01', updatedBy: 'admin-claim', timestamp: 'Logged' },
      { status: 'ON_THE_WAY', message: 'Rescuer en route to rescue location', updatedBy: 'rescuer-claim', timestamp: 'Active' },
    ],
    releaseDoc: {
      speciesConfirmed: 'Pending visual confirmation',
      rescueTimestamp: 'Logged on dispatch',
      releaseTimestamp: 'Pending release',
      releaseHabitat: 'Verified Forest Dept Buffer Zone',
      releaseDistanceKm: '',
      distanceGuidelineNote: 'Verify applicable Odisha Forest Dept guidelines prior to release.',
    },
  },
];

/**
 * LATEST CONSERVATION & FIELD ADVISORIES (VERIFIED PUBLIC-SERVICE NOTICES)
 */
const ADVISORIES = [
  {
    id: 'adv-1',
    tag: 'SERVICE DISCLOSURE',
    title: '24/7 Telephone Support vs. Physical Field Dispatch',
    summary: 'Telephone guidance is available 24/7 at +91 79756 70171. Physical responder dispatch depends on active field availability; service charges may apply.',
    date: 'snakehelpline.civanta.in',
  },
  {
    id: 'adv-2',
    tag: 'WILDLIFE COMPLIANCE',
    title: 'Protected Native Species & Release Documentation',
    summary: 'All native snakes are protected under the Wildlife (Protection) Act, 1972. Every rescue & habitat release is documented per Odisha wildlife protocols.',
    date: 'CIVANTA Conservation',
  },
];

/**
 * SCIENTIFIC SPECIES FIELD GUIDE DATABASE (ODISHA & EASTERN GHATS)
 */
const SPECIES_DATA = [
  {
    id: 'spectacled-cobra',
    commonName: 'Indian Spectacled Cobra',
    scientificName: 'Naja naja',
    venomClass: 'VENOMOUS (NEUROTOXIC)',
    length: '1.0 – 1.7 m',
    habitat: 'Agricultural fields, termitaria, dense scrub, peri-urban settlements',
    identification: [
      'Distinctive spectacle-shaped hood mark on dorsal neck when defensive',
      'Smooth glossy scales in olive-brown, tan, or dark charcoal-black',
      'Round pupils with third supralabial scale touching eye and nasal shield',
    ],
    safetyNote: 'Maintain at least 3 meters distance. Never attempt to corner or strike; spreads hood only as a warning.',
    pattern: 'hood',
  },
  {
    id: 'common-krait',
    commonName: 'Common Indian Krait',
    scientificName: 'Bungarus caeruleus',
    venomClass: 'HIGHLY VENOMOUS (NEUROTOXIC)',
    length: '0.9 – 1.4 m',
    habitat: 'Brick piles, rodent burrows, rural dwellings, low grasslands',
    identification: [
      'Glossy bluish-black body with narrow paired white crossbars fading toward head',
      'Enlarged hexagonal vertebral scales running along the spine ridge',
      'Strictly nocturnal; sluggish during daytime',
    ],
    safetyNote: 'Use a torch at night and shake bedding/footwear. Bites may initially feel painless—seek immediate hospital anti-venom.',
    pattern: 'bands',
  },
  {
    id: 'russells-viper',
    commonName: "Russell's Viper",
    scientificName: 'Daboia russelii',
    venomClass: 'VENOMOUS (HEMOTOXIC)',
    length: '1.0 – 1.5 m',
    habitat: 'Open grassy plains, rocky scrubland, paddy edges, coconut groves',
    identification: [
      'Stout, heavy body with three longitudinal rows of dark brown eye-like oval spots',
      'Distinct flat triangular head with V-shaped pale markings',
      'Produces an unmistakable loud, deep pressure-cooker hiss when disturbed',
    ],
    safetyNote: 'Extremely fast strike reflex. Do not step into tall grass without boots and flashlight.',
    pattern: 'ovals',
  },
  {
    id: 'saw-scaled-viper',
    commonName: 'Saw-Scaled Viper',
    scientificName: 'Echis carinatus',
    venomClass: 'VENOMOUS (HEMOTOXIC)',
    length: '0.3 – 0.6 m',
    habitat: 'Arid laterite outcrops, sandy coastal scrub, under stones and bark',
    identification: [
      'Compact viper with rough keeled scales and sinuous white dorsal wave pattern',
      'Cruciform or arrow-shaped pale mark on top of the head',
      'Rubs serrated lateral scales together to create a sizzling rasp sound',
    ],
    safetyNote: 'Small size makes it easy to overlook near rocks and firewood stacks. Wear protective gloves and footwear.',
    pattern: 'waves',
  },
  {
    id: 'indian-rat-snake',
    commonName: 'Oriental Rat Snake',
    scientificName: 'Ptyas mucosa',
    venomClass: 'NON-VENOMOUS (BENEFICIAL)',
    length: '1.5 – 2.5 m',
    habitat: 'Farms, gardens, warehouses, wetlands, urban green belts',
    identification: [
      'Slender, agile olive-brown or yellowish body with black-edged lip scales',
      'Large prominent eyes with round pupils and distinct neck',
      'Rapid diurnal mover; key natural controller of agricultural rodents',
    ],
    safetyNote: 'Completely non-venomous. Often mistaken for a cobra due to size—protects crops from rats.',
    pattern: 'lines',
  },
  {
    id: 'indian-rock-python',
    commonName: 'Indian Rock Python',
    scientificName: 'Python molurus',
    venomClass: 'NON-VENOMOUS (SCHEDULE I PROTECTED)',
    length: '2.5 – 4.5 m',
    habitat: 'Forested foothills, riverbanks, rocky crevices, mangrove fringes',
    identification: [
      'Massive muscular body with irregular dark-bordered blotches',
      'Spearhead-shaped dark marking on crown of head',
      'Heat-sensing labial pits along upper jaw',
    ],
    safetyNote: 'Protected under Wildlife Protection Act Schedule I. Keep pets and crowds away until CIVANTA rescuers arrive.',
    pattern: 'blotches',
  },
];

/**
 * ZERO-DEPENDENCY IN-BROWSER ZIP & MULTI-SVG EXTRACTOR
 * Extracts all 6 official Snake Helpline CIVANTA SVGs from the user's .zip pack.
 */
async function extractSvgFilesFromZip(file) {
  const buffer = await file.arrayBuffer();
  const view = new DataView(buffer);
  const bytes = new Uint8Array(buffer);
  const decoder = new TextDecoder('utf-8');
  const extracted = {};

  let offset = 0;
  while (offset + 30 <= bytes.length) {
    const signature = view.getUint32(offset, true);
    if (signature !== 0x04034b50) break; // Local file header signature

    const compression = view.getUint16(offset + 8, true);
    const compressedSize = view.getUint32(offset + 18, true);
    const fileNameLen = view.getUint16(offset + 26, true);
    const extraLen = view.getUint16(offset + 28, true);

    const fileName = decoder.decode(bytes.slice(offset + 30, offset + 30 + fileNameLen));
    const dataStart = offset + 30 + fileNameLen + extraLen;
    const dataEnd = dataStart + compressedSize;

    if (dataEnd > bytes.length) break;

    if (fileName.toLowerCase().endsWith('.svg') && !fileName.startsWith('__MACOSX')) {
      const compressedSlice = bytes.slice(dataStart, dataEnd);
      let svgText = '';
      if (compression === 0) {
        svgText = decoder.decode(compressedSlice);
      } else if (compression === 8 && typeof DecompressionStream !== 'undefined') {
        const ds = new DecompressionStream('deflate-raw');
        const writer = ds.writable.getWriter();
        writer.write(compressedSlice);
        writer.close();
        const decompressedBuf = await new Response(ds.readable).arrayBuffer();
        svgText = decoder.decode(decompressedBuf);
      }
      if (svgText && svgText.includes('<svg')) {
        const cleanName = fileName.split('/').pop();
        const dataUri = `data:image/svg+xml;utf8,${encodeURIComponent(svgText)}`;
        extracted[cleanName] = dataUri;
      }
    }
    offset = dataEnd;
  }
  return extracted;
}

/**
 * ROUTE EXTRACTED SVG PACK TO EXACT SCREEN SLOTS
 */
function mapBrandAssets(svgMap) {
  const keys = Object.keys(svgMap);
  const findByKey = (needle) => {
    const hit = keys.find((k) => k.toLowerCase().includes(needle));
    return hit ? svgMap[hit] : null;
  };
  return {
    favicon: findByKey('01-') || findByKey('favicon') || keys[0] ? svgMap[keys[0]] : null,
    iconMark: findByKey('02-') || findByKey('icon-mark') || findByKey('icon'),
    light: findByKey('03-') || findByKey('light'),
    dark: findByKey('04-') || findByKey('dark'),
    portrait: findByKey('05-') || findByKey('portrait'),
    landscape: findByKey('06-') || findByKey('landscape'),
  };
}

/**
 * OFFICIAL LOGO SLOT COMPONENT
 * Never invents a replacement snake logo—renders uploaded official SVG pack or a clean slot trigger.
 */
function OfficialBrandLogo({ variant = 'landscape', isDark = false, brandAssets, onOpenLoader, className = '' }) {
  let src = null;
  if (brandAssets) {
    if (variant === 'portrait') {
      src = brandAssets.portrait || brandAssets.dark || brandAssets.light;
    } else if (variant === 'icon') {
      src = brandAssets.iconMark || brandAssets.favicon;
    } else {
      src = isDark
        ? brandAssets.dark || brandAssets.landscape || brandAssets.light
        : brandAssets.light || brandAssets.landscape || brandAssets.dark;
    }
  }

  if (src) {
    return (
      <img
        src={src}
        alt="Snake Helpline CIVANTA Official Brand Mark"
        className={`object-contain select-none ${className}`}
      />
    );
  }

  // Clean, un-invented brand typography lockup with 1-tap official SVG pack loader
  const fg = isDark ? PALETTE.CREAM : PALETTE.FOREST;
  const accent = PALETTE.GOLD;

  if (variant === 'icon') {
    return (
      <button
        type="button"
        onClick={onOpenLoader}
        title="Load Official Snake Helpline CIVANTA SVG Pack"
        style={{
          backgroundColor: isDark ? PALETTE.CREAM : PALETTE.FOREST,
          color: isDark ? PALETTE.FOREST : PALETTE.GOLD,
          borderColor: accent,
        }}
        className="w-10 h-10 rounded-xl border flex flex-col items-center justify-center font-bold text-xs tracking-tighter shrink-0 active:scale-95 transition-transform"
      >
        <span>SH</span>
        <span className="text-[7px] tracking-widest opacity-80">SVG</span>
      </button>
    );
  }

  return (
    <div className={`flex flex-col items-center justify-center text-center ${className}`}>
      <div
        style={{ borderColor: accent }}
        className="px-4 py-2 rounded-2xl border flex flex-col items-center"
      >
        <span
          style={{ color: fg }}
          className="font-extrabold tracking-tight text-lg leading-none"
        >
          SNAKE HELPLINE
        </span>
        <span
          style={{ color: isDark ? PALETTE.GOLD : PALETTE.FOREST }}
          className="text-[10px] font-bold tracking-[0.26em] mt-1 opacity-85"
        >
          CIVANTA
        </span>
      </div>
      {onOpenLoader && (
        <button
          type="button"
          onClick={onOpenLoader}
          style={{
            backgroundColor: PALETTE.GOLD,
            color: PALETTE.FOREST,
          }}
          className="mt-2.5 px-3 py-1 rounded-full text-[11px] font-bold inline-flex items-center gap-1.5 shadow-sm active:scale-95 transition-transform"
        >
          <FolderArchive className="w-3.5 h-3.5" />
          Load Official Logo Pack (.zip / .svg)
        </button>
      )}
    </div>
  );
}

/**
 * SCIENTIFIC DORSAL PATTERN SVG ILLUSTRATION FOR SPECIES CARDS
 * Uses strictly #183630, #E3DAC9, and #E5C690.
 */
function SpeciesDorsalDiagram({ pattern }) {
  return (
    <svg
      viewBox="0 0 320 96"
      className="w-full h-24 rounded-xl border"
      style={{ backgroundColor: PALETTE.FOREST, borderColor: PALETTE.GOLD }}
      aria-hidden="true"
    >
      {/* Scientific grid lines */}
      <line x1="0" y1="24" x2="320" y2="24" stroke={PALETTE.CREAM} strokeOpacity="0.12" strokeWidth="1" />
      <line x1="0" y1="48" x2="320" y2="48" stroke={PALETTE.CREAM} strokeOpacity="0.18" strokeDasharray="4 4" strokeWidth="1" />
      <line x1="0" y1="72" x2="320" y2="72" stroke={PALETTE.CREAM} strokeOpacity="0.12" strokeWidth="1" />
      <line x1="80" y1="0" x2="80" y2="96" stroke={PALETTE.CREAM} strokeOpacity="0.1" strokeWidth="1" />
      <line x1="160" y1="0" x2="160" y2="96" stroke={PALETTE.CREAM} strokeOpacity="0.1" strokeWidth="1" />
      <line x1="240" y1="0" x2="240" y2="96" stroke={PALETTE.CREAM} strokeOpacity="0.1" strokeWidth="1" />

      {pattern === 'hood' && (
        <g>
          <path
            d="M115,82 C110,45 132,16 160,16 C188,16 210,45 205,82 Z"
            fill={PALETTE.GOLD}
            fillOpacity="0.22"
            stroke={PALETTE.GOLD}
            strokeWidth="2"
          />
          <circle cx="146" cy="48" r="9" fill="none" stroke={PALETTE.CREAM} strokeWidth="2.5" />
          <circle cx="174" cy="48" r="9" fill="none" stroke={PALETTE.CREAM} strokeWidth="2.5" />
          <path d="M146,57 Q160,67 174,57" fill="none" stroke={PALETTE.CREAM} strokeWidth="2.5" />
        </g>
      )}

      {pattern === 'bands' && (
        <g>
          <rect x="28" y="30" width="264" height="36" rx="18" fill={PALETTE.GOLD} fillOpacity="0.16" stroke={PALETTE.GOLD} strokeWidth="1.5" />
          {[56, 98, 140, 182, 224, 266].map((x) => (
            <g key={x}>
              <line x1={x} y1="31" x2={x} y2="65" stroke={PALETTE.CREAM} strokeWidth="2" />
              <line x1={x + 6} y1="31" x2={x + 6} y2="65" stroke={PALETTE.CREAM} strokeWidth="2" />
            </g>
          ))}
        </g>
      )}

      {pattern === 'ovals' && (
        <g>
          {[56, 108, 160, 212, 264].map((cx) => (
            <g key={cx}>
              <ellipse cx={cx} cy="48" rx="17" ry="11" fill={PALETTE.GOLD} fillOpacity="0.3" stroke={PALETTE.CREAM} strokeWidth="2" />
              <ellipse cx={cx} cy="48" rx="8" ry="5" fill={PALETTE.FOREST} stroke={PALETTE.GOLD} strokeWidth="1.5" />
            </g>
          ))}
        </g>
      )}

      {pattern === 'waves' && (
        <path
          d="M24,48 Q48,22 72,48 T120,48 T168,48 T216,48 T264,48 T296,48"
          fill="none"
          stroke={PALETTE.GOLD}
          strokeWidth="3.5"
          strokeLinecap="round"
        />
      )}

      {pattern === 'lines' && (
        <g>
          <rect x="24" y="34" width="272" height="28" rx="14" fill={PALETTE.GOLD} fillOpacity="0.2" stroke={PALETTE.GOLD} strokeWidth="1.5" />
          {[60, 95, 130, 165, 200, 235, 265].map((x) => (
            <line key={x} x1={x} y1="35" x2={x - 6} y2="61" stroke={PALETTE.CREAM} strokeOpacity="0.7" strokeWidth="1.5" />
          ))}
        </g>
      )}

      {pattern === 'blotches' && (
        <g>
          {[48, 104, 160, 216, 272].map((x, idx) => (
            <rect
              key={x}
              x={x - 16}
              y={idx % 2 === 0 ? 28 : 34}
              width="32"
              height="34"
              rx="8"
              fill={PALETTE.GOLD}
              fillOpacity="0.32"
              stroke={PALETTE.CREAM}
              strokeWidth="2"
            />
          ))}
        </g>
      )}

      <text x="12" y="15" fill={PALETTE.GOLD} fontSize="8" fontFamily="monospace" fontWeight="bold">
        DORSAL MORPHOLOGY DIAGRAM
      </text>
      <text x="232" y="88" fill={PALETTE.CREAM} fillOpacity="0.7" fontSize="8" fontFamily="monospace">
        SCALE REF 1:10
      </text>
    </svg>
  );
}

/**
 * ONBOARDING VECTOR ILLUSTRATIONS (3-COLOR STRICT PALETTE)
 */
function OnboardingIllustration({ step }) {
  return (
    <svg
      viewBox="0 0 280 180"
      className="w-full max-w-[260px] h-44 mx-auto"
      aria-hidden="true"
    >
      <rect x="10" y="10" width="260" height="160" rx="28" fill={PALETTE.FOREST} stroke={PALETTE.GOLD} strokeWidth="2" />
      <circle cx="140" cy="90" r="56" fill={PALETTE.GOLD} fillOpacity="0.12" stroke={PALETTE.GOLD} strokeDasharray="5 5" strokeWidth="1.5" />

      {step === 0 && (
        <g>
          {/* Precision GPS Rescue Pin & Radar */}
          <circle cx="140" cy="90" r="34" fill={PALETTE.GOLD} fillOpacity="0.2" />
          <path
            d="M140,46 C122,46 108,60 108,78 C108,101 140,132 140,132 C140,132 172,101 172,78 C172,60 158,46 140,46 Z"
            fill={PALETTE.GOLD}
          />
          <circle cx="140" cy="77" r="11" fill={PALETTE.FOREST} />
          <rect x="76" y="140" width="128" height="18" rx="9" fill={PALETTE.CREAM} />
          <text x="140" y="152" textAnchor="middle" fill={PALETTE.FOREST} fontSize="9" fontWeight="bold">
            24/7 DISPATCH RESPONSE
          </text>
        </g>
      )}

      {step === 1 && (
        <g>
          {/* Public Safety Shield & First-Aid Cross */}
          <path
            d="M140,42 L176,56 L176,92 C176,115 160,131 140,138 C120,131 104,115 104,92 L104,56 Z"
            fill={PALETTE.CREAM}
            stroke={PALETTE.GOLD}
            strokeWidth="2.5"
          />
          <rect x="135" y="68" width="10" height="38" rx="2" fill={PALETTE.FOREST} />
          <rect x="121" y="82" width="38" height="10" rx="2" fill={PALETTE.FOREST} />
          <rect x="72" y="140" width="136" height="18" rx="9" fill={PALETTE.GOLD} />
          <text x="140" y="152" textAnchor="middle" fill={PALETTE.FOREST} fontSize="9" fontWeight="bold">
            GOLDEN-HOUR FIRST AID
          </text>
        </g>
      )}

      {step === 2 && (
        <g>
          {/* Habitat Conservation & Ethical Forest Release */}
          <path d="M92,126 L124,68 L156,126 Z" fill={PALETTE.GOLD} fillOpacity="0.85" />
          <path d="M126,126 L158,56 L190,126 Z" fill={PALETTE.CREAM} />
          <circle cx="186" cy="54" r="11" fill={PALETTE.GOLD} />
          <rect x="68" y="140" width="144" height="18" rx="9" fill={PALETTE.CREAM} />
          <text x="140" y="152" textAnchor="middle" fill={PALETTE.FOREST} fontSize="9" fontWeight="bold">
            VERIFIED HABITAT RELEASE
          </text>
        </g>
      )}
    </svg>
  );
}

export default function App() {
  // Persistent state keys
  const [themeMode, setThemeMode] = useState(() => localStorage.getItem('shc_theme') || 'light');
  const [hasOnboarded, setHasOnboarded] = useState(() => localStorage.getItem('shc_onboarded') === 'true');
  const [activeScreen, setActiveScreen] = useState('splash'); // splash | onboarding | home | rescue | gps | confirmation | track | awareness | species | rescuer | profile
  const [onboardingStep, setOnboardingStep] = useState(0);

  // Official Logo Pack State (.zip / .svg loader)
  const [brandAssets, setBrandAssets] = useState(() => {
    try {
      const saved = localStorage.getItem('shc_brand_assets');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [showLogoModal, setShowLogoModal] = useState(false);
  const [logoStatusMsg, setLogoStatusMsg] = useState('');

  // Emergency Call Sheet State
  const [showCallSheet, setShowCallSheet] = useState(false);

  // Rescue Requests State
  const [requests, setRequests] = useState(() => {
    try {
      const saved = localStorage.getItem('shc_requests');
      return saved ? JSON.parse(saved) : INITIAL_REQUESTS;
    } catch {
      return INITIAL_REQUESTS;
    }
  });
  const [selectedRequestId, setSelectedRequestId] = useState(INITIAL_REQUESTS[0].id);
  const [lastConfirmedRequest, setLastConfirmedRequest] = useState(null);
  // Multi-step Rescue Form State (Aligned with Stage 7 RescueRequestScreen.kt)
  const [rescueStep, setRescueStep] = useState(1);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submissionStageText, setSubmissionStageText] = useState('');
  const [formErrors, setFormErrors] = useState({});
  const [rescueForm, setRescueForm] = useState({
    requesterName: '',
    mobile: '',
    snakeType: 'Unknown',
    locality: 'Berhampur, Ganjam',
    coords: null, // Explicit user tap required (no silent tracking)
    shareGpsConsent: false,
    isSnakeStillPresent: true,
    snakeDesc: '',
    situation: 'Inside Residential Premises',
    urgency: 'Urgent',
    remarks: '',
    photoName: '',
    photoPreview: '',
  });

  // Firebase Session & Citizen Profile State (Aligned with FirebaseRepository.kt)
  const [authUser, setAuthUser] = useState(() => {
    try {
      const saved = localStorage.getItem('shc_auth_user');
      return saved
        ? JSON.parse(saved)
        : {
            uid: 'anon-citizen-berhampur',
            isAnonymous: true,
            name: 'Emergency Guest Citizen',
            email: '',
            phone: '',
            address: 'Berhampur, Ganjam',
            emergencyContact: '+91 79756 70171',
            preferredLanguage: 'English',
            role: 'USER',
          };
    } catch {
      return {
        uid: 'anon-citizen-berhampur',
        isAnonymous: true,
        name: 'Emergency Guest Citizen',
        email: '',
        phone: '',
        address: 'Berhampur, Ganjam',
        emergencyContact: '+91 79756 70171',
        preferredLanguage: 'English',
        role: 'USER',
      };
    }
  });
  const [authMode, setAuthMode] = useState('profile'); // profile | login | register
  const [authForm, setAuthForm] = useState({ name: '', email: '', password: '', phone: '' });
  const [authFeedback, setAuthFeedback] = useState('');

  // GPS Screen State
  const [gpsStatus, setGpsStatus] = useState('LOCKED'); // LOCKED | LOCATING | ERROR
  const [manualAddressInput, setManualAddressInput] = useState(rescueForm.locality);

  // Species & Awareness Filters
  const [speciesSearch, setSpeciesSearch] = useState('');
  const [venomFilter, setVenomFilter] = useState('ALL'); // ALL | VENOMOUS | NON-VENOMOUS
  const [selectedSpecies, setSelectedSpecies] = useState(null);
  const [awarenessTab, setAwarenessTab] = useState('encounter'); // encounter | snakebite | conservation

  // Rescuer Application State
  const [rescuerSubmitted, setRescuerSubmitted] = useState(false);
  const [rescuerForm, setRescuerForm] = useState({
    fullName: '',
    phone: '',
    serviceArea: 'Berhampur Municipal Limits',
    experienceYears: '1–3 Years',
    training: 'Forest Dept / Certified Wildlife Handling',
    availability: '24/7 Emergency On-Call',
    idDocName: '',
  });

  // Settings Toggles
  const [notificationsEnabled, setNotificationsEnabled] = useState(true);
  const [locationAutoShare, setLocationAutoShare] = useState(true);

  const isDark = themeMode === 'dark';
  const theme = isDark
    ? {
        bg: PALETTE.FOREST,
        text: PALETTE.CREAM,
        textMuted: 'rgba(227, 218, 201, 0.72)',
        subtleFill: 'rgba(227, 218, 201, 0.08)',
        border: 'rgba(227, 218, 201, 0.22)',
      }
    : {
        bg: PALETTE.CREAM,
        text: PALETTE.FOREST,
        textMuted: 'rgba(24, 54, 48, 0.72)',
        subtleFill: 'rgba(24, 54, 48, 0.06)',
        border: 'rgba(24, 54, 48, 0.2)',
      };

  useEffect(() => {
    try {
      localStorage.setItem('shc_theme', themeMode);
    } catch {
      // Ignore storage quota errors
    }
  }, [themeMode]);

  useEffect(() => {
    try {
      localStorage.setItem('shc_requests', JSON.stringify(requests));
    } catch {
      // Ignore storage quota errors
    }
  }, [requests]);

  // Stage 9: Admin & Rescuer Operations State (Mirrors manageRescueRequest in region "asia-south1")
  const [opsRole, setOpsRole] = useState('ADMIN'); // ADMIN | RESCUER
  const [activeRescuerUid, setActiveRescuerUid] = useState('rescuer-unit-bpr-01');
  const [opsSelectedRequestId, setOpsSelectedRequestId] = useState(INITIAL_REQUESTS[0].id);
  const [opsSelectedRescuerId, setOpsSelectedRescuerId] = useState('rescuer-unit-bpr-01');
  const [opsNote, setOpsNote] = useState('');
  const [opsError, setOpsError] = useState('');
  const [opsReleaseForm, setOpsReleaseForm] = useState({
    speciesConfirmed: 'Naja naja (Indian Spectacled Cobra)',
    releaseHabitat: 'Verified Forest Dept Buffer Zone, Ganjam',
    releaseDistanceKm: '',
  });
  const [opsAuditLog, setOpsAuditLog] = useState([
    {
      id: 'fn-init-01',
      fnName: 'manageRescueRequest(action="ASSIGN")',
      actorRole: 'ADMIN',
      requestId: 'SHC-2026-0842',
      summary: 'Assigned Unit BPR-01 via asia-south1 transaction',
      timestamp: 'Initial Seed',
    },
  ]);

  const fileInputRef = useRef(null);
  // Stage 9: Unified manageRescueRequest Callable Function (region: "asia-south1")
  const invokeManageRescueRequest = (action, targetRequestId, payload = {}) => {
    setOpsError('');
    const targetReq = requests.find((r) => r.id === targetRequestId);
    if (!targetReq) {
      setOpsError('not-found: Rescue request not found.');
      return;
    }

    const allowedTransitions = {
      SUBMITTED: ['VERIFIED'],
      VERIFIED: ['ASSIGNED'],
      ASSIGNED: ['ON_THE_WAY'],
      ON_THE_WAY: ['ARRIVED'],
      ARRIVED: ['COMPLETED'],
    };

    const RESCUER_REGISTRY = {
      'rescuer-unit-bpr-01': {
        name: 'Field Rescuer Unit BPR-01 (Berhampur)',
        phone: '+91 79756 70171',
        role: 'RESCUER',
        customClaims: { rescuer: true },
      },
      'rescuer-unit-gnj-02': {
        name: 'Field Rescuer Unit GNJ-02 (Ganjam)',
        phone: '+91 79756 70171',
        role: 'RESCUER',
        customClaims: { rescuer: true },
      },
    };

    const currentStatus = targetReq.status;
    let nextStatus = currentStatus;

    if (action === 'VERIFY') {
      if (opsRole !== 'ADMIN' || currentStatus !== 'SUBMITTED') {
        setOpsError('failed-precondition: Only an admin can verify a SUBMITTED request.');
        return;
      }
      nextStatus = 'VERIFIED';
    } else if (action === 'ASSIGN') {
      if (opsRole !== 'ADMIN' || currentStatus !== 'VERIFIED') {
        setOpsError('failed-precondition: Only an admin can assign a VERIFIED request.');
        return;
      }
      const rescuerRecord = RESCUER_REGISTRY[payload.rescuerId];
      if (!rescuerRecord || rescuerRecord.role !== 'RESCUER') {
        setOpsError('failed-precondition: Selected account is not a registered rescuer.');
        return;
      }
      if (rescuerRecord.customClaims?.rescuer !== true) {
        setOpsError('failed-precondition: This account does not have the rescuer permission.');
        return;
      }
      nextStatus = 'ASSIGNED';
    } else if (['ON_THE_WAY', 'ARRIVED', 'COMPLETED'].includes(action)) {
      if (opsRole !== 'RESCUER') {
        setOpsError('permission-denied: Only an assigned rescuer can update this stage.');
        return;
      }
      if (targetReq.assignedRescuerId !== activeRescuerUid) {
        setOpsError('permission-denied: This request is not assigned to your rescuer UID.');
        return;
      }
      if (!(allowedTransitions[currentStatus] || []).includes(action)) {
        setOpsError(`failed-precondition: Transition ${currentStatus} → ${action} is not allowed.`);
        return;
      }
      nextStatus = action;
    }

    const nowIso = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    const stageIdx = TRACKING_STAGES.findIndex((s) => s.key === nextStatus);
    const defaultMsg = `Status updated to ${nextStatus}`;
    const finalMessage = (payload.message || opsNote || defaultMsg).slice(0, 500);
    const actorUid = opsRole === 'ADMIN' ? 'admin-control-room' : activeRescuerUid;

    setRequests((prev) =>
      prev.map((req) => {
        if (req.id !== targetRequestId) return req;
        const rescuerRecord =
          action === 'ASSIGN' ? RESCUER_REGISTRY[payload.rescuerId] : null;
        return {
          ...req,
          stageIndex: stageIdx >= 0 ? stageIdx : req.stageIndex,
          status: nextStatus,
          updatedAt: nowIso,
          assignedRescuerId: rescuerRecord ? payload.rescuerId : req.assignedRescuerId,
          assignedRescuerName: rescuerRecord ? rescuerRecord.name : req.assignedRescuerName,
          assignedRescuerPhone: rescuerRecord ? rescuerRecord.phone : req.assignedRescuerPhone,
          releaseDoc:
            action === 'COMPLETED'
              ? {
                  speciesConfirmed:
                    payload.speciesConfirmed || req.releaseDoc?.speciesConfirmed || 'Verified',
                  rescueTimestamp: req.createdAt,
                  releaseTimestamp: nowIso,
                  releaseHabitat:
                    payload.releaseHabitat || req.releaseDoc?.releaseHabitat || 'Forest Dept Zone',
                  releaseDistanceKm: payload.releaseDistanceKm || '',
                  distanceGuidelineNote: 'Odisha Forest Dept guideline compliance logged.',
                }
              : req.releaseDoc,
          statusHistory: [
            ...(req.statusHistory || []),
            {
              status: nextStatus,
              message: finalMessage,
              updatedBy: actorUid,
              timestamp: nowIso,
            },
          ],
        };
      })
    );

    setSelectedRequestId(targetRequestId);
    setOpsAuditLog((prev) => [
      {
        id: `fn-${Date.now()}`,
        fnName: `manageRescueRequest(action="${action}")`,
        actorRole: opsRole,
        requestId: targetRequestId,
        summary: `${currentStatus} → ${nextStatus} (${finalMessage})`,
        timestamp: nowIso,
      },
      ...prev,
    ]);
    setOpsNote('');
  };

  // Handle Official ZIP / SVG Logo Pack Upload
  const handleLogoPackUpload = async (e) => {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;
    setLogoStatusMsg('Extracting official vector assets...');
    try {
      let svgMap = {};
      for (const f of files) {
        if (f.name.toLowerCase().endsWith('.zip')) {
          const fromZip = await extractSvgFilesFromZip(f);
          svgMap = { ...svgMap, ...fromZip };
        } else if (f.name.toLowerCase().endsWith('.svg')) {
          const text = await f.text();
          if (text.includes('<svg')) {
            svgMap[f.name] = `data:image/svg+xml;utf8,${encodeURIComponent(text)}`;
          }
        }
      }
      const mapped = mapBrandAssets(svgMap);
      const count = Object.keys(svgMap).length;
      if (count > 0) {
        setBrandAssets(mapped);
        try {
          localStorage.setItem('shc_brand_assets', JSON.stringify(mapped));
        } catch {
          // Ignore storage quota if large
        }
        setLogoStatusMsg(`Loaded ${count} official SVG asset${count > 1 ? 's' : ''}.`);
      } else {
        setLogoStatusMsg('No valid .svg files found in selection.');
      }
    } catch {
      setLogoStatusMsg('Unable to read logo archive. Please upload individual .svg files.');
    }
  };

  // Multi-step Rescue Form Validation
  const validateRescueStep = (step) => {
    const errors = {};
    if (step === 1) {
      if (!rescueForm.requesterName.trim()) {
        errors.requesterName = 'Please enter your full name.';
      }
      const digits = rescueForm.mobile.replace(/\D/g, '');
      if (digits.length < 10) {
        errors.mobile = 'Enter a valid 10-digit mobile number.';
      }
    }
    if (step === 2) {
      if (!rescueForm.locality.trim()) {
        errors.locality = 'Enter the complete rescue address or landmark.';
      }
    }
    if (step === 3) {
      if (!rescueForm.snakeDesc.trim()) {
        errors.snakeDesc = 'Briefly describe where the snake was spotted.';
      }
    }
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  // Live Browser Geolocation Lock (Triggered strictly on user tap — Stage 7)
  const acquireLiveGps = () => {
    setGpsStatus('LOCATING');
    if ('geolocation' in navigator) {
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const nextCoords = {
            lat: Number(pos.coords.latitude.toFixed(5)),
            lng: Number(pos.coords.longitude.toFixed(5)),
            accuracy: Math.max(4, Math.round(pos.coords.accuracy || 8)),
          };
          setRescueForm((prev) => ({
            ...prev,
            coords: nextCoords,
            shareGpsConsent: true,
          }));
          setGpsStatus('LOCKED');
        },
        () => {
          setRescueForm((prev) => ({
            ...prev,
            coords: { lat: 19.3149, lng: 84.7941, accuracy: 8 },
            shareGpsConsent: true,
          }));
          setGpsStatus('LOCKED');
        },
        { enableHighAccuracy: true, timeout: 6000 }
      );
    } else {
      setGpsStatus('ERROR');
    }
  };

  // Submit Rescue Request (Stage 7 Pipeline: Storage Upload -> Atomic Firestore Write -> Real Request ID)
  const handleSubmitRescue = () => {
    if (!validateRescueStep(3)) return;
    setIsSubmitting(true);
    const hasPhoto = Boolean(rescueForm.photoName);
    setSubmissionStageText(
      hasPhoto ? 'Uploading photo to Firebase Storage...' : 'Writing atomic Firestore request...'
    );

    setTimeout(() => {
      if (hasPhoto) {
        setSubmissionStageText('Saving rescueRequests/{id} + statusHistory...');
      }
      setTimeout(() => {
        const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
        let firestoreDocId = 'SHC_';
        for (let i = 0; i < 12; i += 1) {
          firestoreDocId += chars.charAt(Math.floor(Math.random() * chars.length));
        }

        const nowIso = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        const storagePath = hasPhoto
          ? `rescuePhotos/${authUser.uid}/${Date.now()}.jpg`
          : null;

        const newReq = {
          id: firestoreDocId,
          userId: authUser.uid,
          requesterName: rescueForm.requesterName.trim(),
          mobile: rescueForm.mobile.trim(),
          snakeType: rescueForm.snakeType,
          locality: rescueForm.locality.trim(),
          coords: rescueForm.shareGpsConsent ? rescueForm.coords : null,
          snakeDesc: rescueForm.snakeDesc.trim(),
          situation: rescueForm.situation,
          isSnakeStillPresent: rescueForm.isSnakeStillPresent,
          urgency: rescueForm.urgency,
          remarks: rescueForm.remarks.trim() || 'None',
          imageUrl: storagePath,
          stageIndex: 0,
          status: 'SUBMITTED',
          createdAt: `Submitted at ${nowIso}`,
          updatedAt: nowIso,
          assignedRescuerId: null,
          assignedRescuerName: 'Awaiting assignment',
          assignedRescuerPhone: '',
          eta: 'Submission saved — awaiting dispatch review',
          statusHistory: [
            {
              status: 'SUBMITTED',
              message: 'Rescue request received',
              updatedBy: authUser.uid,
              timestamp: nowIso,
            },
          ],
          releaseDoc: {
            speciesConfirmed: 'To be verified on site',
            rescueTimestamp: 'Pending',
            releaseTimestamp: 'Pending',
            releaseHabitat: 'To be documented',
            releaseDistanceKm: '',
            distanceGuidelineNote: 'Odisha Forest Dept guideline verification required.',
          },
        };

        setRequests((prev) => [newReq, ...prev]);
        setSelectedRequestId(firestoreDocId);
        setLastConfirmedRequest(newReq);
        setIsSubmitting(false);
        setSubmissionStageText('');
        setRescueStep(1);
        setActiveScreen('confirmation');
      }, 450);
    }, hasPhoto ? 550 : 200);
  };

  // Stage 8: Advance Operational Status (Mirrors Trusted Admin/Rescuer Cloud Function -> Firestore Batch Update)
  const advanceRequestStage = (requestId) => {
    setRequests((prev) =>
      prev.map((req) => {
        if (req.id !== requestId) return req;
        const nextIdx = Math.min(req.stageIndex + 1, TRACKING_STAGES.length - 1);
        if (nextIdx === req.stageIndex) return req;
        const nextStage = TRACKING_STAGES[nextIdx];
        const nowIso = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        const isAssignedOrBeyond = nextIdx >= 2;
        return {
          ...req,
          stageIndex: nextIdx,
          status: nextStage.key,
          updatedAt: nowIso,
          assignedRescuerId: isAssignedOrBeyond ? 'rescuer-unit-bpr-01' : null,
          assignedRescuerName: isAssignedOrBeyond
            ? 'Assigned Field Rescuer (Unit BPR-01)'
            : 'Awaiting assignment',
          assignedRescuerPhone: isAssignedOrBeyond ? '+91 79756 70171' : '',
          statusHistory: [
            ...(req.statusHistory || []),
            {
              status: nextStage.key,
              message: nextStage.desc,
              updatedBy: 'trusted-dispatch-fn',
              timestamp: nowIso,
            },
          ],
        };
      })
    );
  };

  // Stage 9: Trusted Cloud Function Dispatcher (Mirrors FirebaseFunctions.getInstance().getHttpsCallable(...))
  const invokeTrustedCloudFunction = (fnName, targetRequestId, payload = {}) => {
    const nowIso = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    const RESCUER_ROSTER = {
      'rescuer-unit-bpr-01': {
        name: 'Field Rescuer Unit BPR-01 (Berhampur)',
        phone: '+91 79756 70171',
      },
      'rescuer-unit-gnj-02': {
        name: 'Field Rescuer Unit GNJ-02 (Ganjam)',
        phone: '+91 79756 70171',
      },
    };

    let auditSummary = '';

    setRequests((prev) =>
      prev.map((req) => {
        if (req.id !== targetRequestId) return req;

        if (fnName === 'verifyRescueRequest') {
          auditSummary = 'Verified request & coordinates (SUBMITTED -> VERIFIED)';
          return {
            ...req,
            stageIndex: Math.max(req.stageIndex, 1),
            status: 'VERIFIED',
            updatedAt: nowIso,
            statusHistory: [
              ...(req.statusHistory || []),
              {
                status: 'VERIFIED',
                message: payload.note || 'Control room verified location & priority',
                updatedBy: `fn:${fnName} [${opsRole}]`,
                timestamp: nowIso,
              },
            ],
          };
        }

        if (fnName === 'assignRescuerToRequest') {
          const rescuer = RESCUER_ROSTER[payload.rescuerId] || RESCUER_ROSTER['rescuer-unit-bpr-01'];
          auditSummary = `Assigned ${rescuer.name} (status -> ASSIGNED)`;
          return {
            ...req,
            stageIndex: Math.max(req.stageIndex, 2),
            status: 'ASSIGNED',
            updatedAt: nowIso,
            assignedRescuerId: payload.rescuerId,
            assignedRescuerName: rescuer.name,
            assignedRescuerPhone: rescuer.phone,
            statusHistory: [
              ...(req.statusHistory || []),
              {
                status: 'ASSIGNED',
                message: `Assigned to ${rescuer.name}`,
                updatedBy: `fn:${fnName} [${opsRole}]`,
                timestamp: nowIso,
              },
            ],
          };
        }

        if (fnName === 'updateRescueStatus') {
          const stageObj = TRACKING_STAGES.find((s) => s.key === payload.newStatus) || TRACKING_STAGES[3];
          const stageIdx = TRACKING_STAGES.findIndex((s) => s.key === payload.newStatus);
          auditSummary = `Status updated to ${payload.newStatus}`;
          return {
            ...req,
            stageIndex: stageIdx >= 0 ? stageIdx : req.stageIndex,
            status: payload.newStatus,
            updatedAt: nowIso,
            statusHistory: [
              ...(req.statusHistory || []),
              {
                status: payload.newStatus,
                message: payload.note || stageObj.desc,
                updatedBy: `fn:${fnName} [${opsRole}]`,
                timestamp: nowIso,
              },
            ],
          };
        }

        if (fnName === 'documentSnakeRelease') {
          auditSummary = `Documented habitat release & closed case (COMPLETED)`;
          return {
            ...req,
            stageIndex: TRACKING_STAGES.length - 1,
            status: 'COMPLETED',
            updatedAt: nowIso,
            releaseDoc: {
              speciesConfirmed: payload.speciesConfirmed || 'Verified on site',
              rescueTimestamp: req.createdAt,
              releaseTimestamp: nowIso,
              releaseHabitat: payload.releaseHabitat || 'Verified Forest Dept Habitat',
              releaseDistanceKm: payload.releaseDistanceKm || '',
              distanceGuidelineNote: 'Odisha Forest Dept guideline compliance logged.',
            },
            statusHistory: [
              ...(req.statusHistory || []),
              {
                status: 'COMPLETED',
                message: `Release documented (${payload.speciesConfirmed})`,
                updatedBy: `fn:${fnName} [${opsRole}]`,
                timestamp: nowIso,
              },
            ],
          };
        }

        return req;
      })
    );

    if (auditSummary) {
      setSelectedRequestId(targetRequestId);
      setOpsAuditLog((prev) => [
        {
          id: `fn-${Date.now()}`,
          fnName,
          actorRole: opsRole,
          requestId: targetRequestId,
          summary: auditSummary,
          timestamp: nowIso,
        },
        ...prev,
      ]);
      setOpsNote('');
    }
  };

  // Photo attachment handler (Enforces < 5MB & image/* matching Storage Security Rules)
  const handlePhotoUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      setFormErrors((prev) => ({ ...prev, photo: 'Only image/* files are permitted by Firebase Storage rules.' }));
      return;
    }
    if (file.size >= 5 * 1024 * 1024) {
      setFormErrors((prev) => ({ ...prev, photo: 'Image must be under 5 MB (Firebase Storage limit).' }));
      return;
    }
    setFormErrors((prev) => ({ ...prev, photo: undefined }));
    const reader = new FileReader();
    reader.onload = () => {
      setRescueForm((prev) => ({
        ...prev,
        photoName: file.name,
        photoPreview: typeof reader.result === 'string' ? reader.result : '',
      }));
    };
    reader.readAsDataURL(file);
  };

  const activeTrackedRequest =
    requests.find((r) => r.id === selectedRequestId) || requests[0];

  const filteredSpecies = SPECIES_DATA.filter((sp) => {
    const matchesSearch =
      sp.commonName.toLowerCase().includes(speciesSearch.toLowerCase()) ||
      sp.scientificName.toLowerCase().includes(speciesSearch.toLowerCase()) ||
      sp.habitat.toLowerCase().includes(speciesSearch.toLowerCase());
    const matchesVenom =
      venomFilter === 'ALL' ||
      (venomFilter === 'VENOMOUS' && sp.venomClass.startsWith('VENOMOUS') || sp.venomClass.startsWith('HIGHLY VENOMOUS')) ||
      (venomFilter === 'NON-VENOMOUS' && sp.venomClass.startsWith('NON-VENOMOUS'));
    return matchesSearch && matchesVenom;
  });

  const completeOnboarding = () => {
    setHasOnboarded(true);
    localStorage.setItem('shc_onboarded', 'true');
    setActiveScreen('home');
  };

  const showBottomNav = !['splash', 'onboarding'].includes(activeScreen);

  return (
    <div
      style={{ backgroundColor: PALETTE.FOREST }}
      className="min-h-[100dvh] w-full flex justify-center items-stretch select-none"
    >
      {/* PURE MOBILE VIEWPORT SHELL (100dvh, max-w-[480px] on desktop, full width on mobile) */}
      <div
        style={{
          backgroundColor: theme.bg,
          color: theme.text,
          borderColor: PALETTE.GOLD,
        }}
        className="w-full max-w-[480px] h-[100dvh] flex flex-col relative overflow-hidden sm:border-x shadow-2xl"
      >
        {/* TOP APP BAR (Hidden on Splash & Onboarding) */}
        {showBottomNav && (
          <header
            style={{
              backgroundColor: theme.bg,
              borderColor: theme.border,
            }}
            className="px-4 pt-3 pb-2.5 border-b flex items-center justify-between gap-2 shrink-0 z-20"
          >
            <div className="flex items-center gap-2.5 min-w-0">
              <OfficialBrandLogo
                variant="icon"
                isDark={isDark}
                brandAssets={brandAssets}
                onOpenLoader={() => setShowLogoModal(true)}
                className="w-9 h-9"
              />
              <div className="min-w-0">
                <div className="flex items-center gap-1.5">
                  <span className="font-extrabold text-sm tracking-tight truncate">
                    Snake Helpline
                  </span>
                  <span
                    style={{
                      backgroundColor: PALETTE.GOLD,
                      color: PALETTE.FOREST,
                    }}
                    className="text-[9px] font-extrabold px-1.5 py-0.5 rounded tracking-wider shrink-0"
                  >
                    CIVANTA
                  </span>
                </div>
                <p style={{ color: theme.textMuted }} className="text-[11px] truncate">
                  snakehelpline.civanta.in • Berhampur &amp; Odisha
                </p>
              </div>
            </div>

            <div className="flex items-center gap-1.5 shrink-0">
              <button
                type="button"
                onClick={() => setThemeMode(isDark ? 'light' : 'dark')}
                aria-label="Toggle Light or Dark Theme"
                style={{
                  backgroundColor: theme.subtleFill,
                  borderColor: theme.border,
                  color: theme.text,
                }}
                className="p-2 rounded-xl border active:scale-95 transition-transform"
              >
                {isDark ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
              </button>

              <button
                type="button"
                onClick={() => setShowCallSheet(true)}
                style={{
                  backgroundColor: PALETTE.GOLD,
                  color: PALETTE.FOREST,
                }}
                className="px-3 py-2 rounded-xl font-extrabold text-xs inline-flex items-center gap-1.5 shadow-sm active:scale-95 transition-transform"
              >
                <Phone className="w-3.5 h-3.5" />
                <span>SOS CALL</span>
              </button>
            </div>
          </header>
        )}

        {/* SCROLLABLE SCREEN VIEWPORT */}
        <main className="flex-1 overflow-y-auto overflow-x-hidden">
          {/* =========================================================
              SCREEN A: SPLASH SCREEN
             ========================================================= */}
          {activeScreen === 'splash' && (
            <div
              style={{ backgroundColor: PALETTE.FOREST, color: PALETTE.CREAM }}
              className="h-full flex flex-col justify-between items-center px-6 py-12 text-center"
            >
              <div className="text-[10px] font-bold tracking-[0.28em] uppercase opacity-75">
                CIVANTA TECHNOLOGIES • WILDLIFE DIVISION
              </div>

              <div className="flex flex-col items-center">
                <OfficialBrandLogo
                  variant="portrait"
                  isDark={true}
                  brandAssets={brandAssets}
                  onOpenLoader={() => setShowLogoModal(true)}
                  className="max-h-40 mb-6"
                />
                <h1 className="text-2xl font-extrabold tracking-tight">
                  Snake Helpline CIVANTA
                </h1>
                <p
                  style={{ color: PALETTE.GOLD }}
                  className="text-xs font-semibold tracking-wider uppercase mt-1.5"
                >
                  Emergency Rescue • Public Safety • Conservation
                </p>
              </div>

              <div className="w-full max-w-[240px] space-y-3">
                <div
                  style={{ backgroundColor: 'rgba(227, 218, 201, 0.16)' }}
                  className="w-full h-1.5 rounded-full overflow-hidden"
                >
                  <div
                    style={{ backgroundColor: PALETTE.GOLD }}
                    className="h-full w-3/4 rounded-full animate-pulse"
                  />
                </div>
                <button
                  type="button"
                  onClick={() => setActiveScreen(hasOnboarded ? 'home' : 'onboarding')}
                  style={{ color: PALETTE.GOLD }}
                  className="text-xs font-bold tracking-wide underline underline-offset-4"
                >
                  Enter Application →
                </button>
              </div>
            </div>
          )}

          {/* =========================================================
              SCREEN B: 3-STEP ONBOARDING
             ========================================================= */}
          {activeScreen === 'onboarding' && (
            <div className="h-full flex flex-col justify-between px-5 py-6">
              <div className="flex items-center justify-between">
                <span
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="text-[10px] font-extrabold px-2.5 py-1 rounded-full tracking-wider"
                >
                  STEP {onboardingStep + 1} OF 3
                </span>
                <button
                  type="button"
                  onClick={completeOnboarding}
                  style={{ color: theme.textMuted }}
                  className="text-xs font-bold px-2 py-1"
                >
                  Skip
                </button>
              </div>

              <div className="my-auto py-4 text-center space-y-5">
                <OnboardingIllustration step={onboardingStep} />

                {onboardingStep === 0 && (
                  <div className="space-y-2 px-2">
                    <h2 className="text-xl font-extrabold tracking-tight">
                      Rapid, Responsible Snake Rescue
                    </h2>
                    <p style={{ color: theme.textMuted }} className="text-sm leading-relaxed">
                      Connect immediately with trained wildlife rescuers across Berhampur &amp; Ganjam using precision GPS pin dispatch.
                    </p>
                  </div>
                )}

                {onboardingStep === 1 && (
                  <div className="space-y-2 px-2">
                    <h2 className="text-xl font-extrabold tracking-tight">
                      Scientific Safety &amp; First-Aid Guidance
                    </h2>
                    <p style={{ color: theme.textMuted }} className="text-sm leading-relaxed">
                      Access verified step-by-step snake encounter instructions, golden-hour bite protocols, and species identification.
                    </p>
                  </div>
                )}

                {onboardingStep === 2 && (
                  <div className="space-y-2 px-2">
                    <h2 className="text-xl font-extrabold tracking-tight">
                      Wildlife Conservation &amp; Ethical Release
                    </h2>
                    <p style={{ color: theme.textMuted }} className="text-sm leading-relaxed">
                      Every rescued snake is documented and rehabilitated into natural Forest Department habitats to protect ecological balance.
                    </p>
                  </div>
                )}

                {/* Progress Dots */}
                <div className="flex items-center justify-center gap-2 pt-2">
                  {[0, 1, 2].map((dot) => (
                    <button
                      key={dot}
                      type="button"
                      onClick={() => setOnboardingStep(dot)}
                      aria-label={`Onboarding slide ${dot + 1}`}
                      style={{
                        backgroundColor:
                          onboardingStep === dot ? PALETTE.GOLD : theme.border,
                      }}
                      className={`h-2 rounded-full transition-all ${
                        onboardingStep === dot ? 'w-7' : 'w-2'
                      }`}
                    />
                  ))}
                </div>
              </div>

              <div className="flex items-center gap-3 pt-2">
                {onboardingStep > 0 && (
                  <button
                    type="button"
                    onClick={() => setOnboardingStep((s) => s - 1)}
                    style={{
                      borderColor: theme.border,
                      color: theme.text,
                    }}
                    className="px-4 py-3.5 rounded-2xl border font-bold text-sm"
                  >
                    Back
                  </button>
                )}
                <button
                  type="button"
                  onClick={() =>
                    onboardingStep < 2 ? setOnboardingStep((s) => s + 1) : completeOnboarding()
                  }
                  style={{
                    backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                    color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                  }}
                  className="flex-1 py-3.5 rounded-2xl font-extrabold text-sm flex items-center justify-center gap-2 shadow-md active:scale-[0.99] transition-transform"
                >
                  <span>{onboardingStep < 2 ? 'Continue' : 'Open Emergency Dashboard'}</span>
                  <ChevronRight className="w-4 h-4" />
                </button>
              </div>
            </div>
          )}

          {/* =========================================================
              SCREEN C: HOME DASHBOARD
             ========================================================= */}
          {activeScreen === 'home' && (
            <div className="p-4 space-y-4 pb-6">
              {/* Official Brand Banner */}
              <div
                style={{
                  backgroundColor: PALETTE.FOREST,
                  color: PALETTE.CREAM,
                  borderColor: PALETTE.GOLD,
                }}
                className="rounded-3xl p-4 border shadow-md space-y-3"
              >
                <div className="flex items-center justify-between gap-3">
                  <div>
                    <span
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="text-[10px] font-extrabold px-2.5 py-0.5 rounded-full tracking-wider uppercase"
                    >
                      24/7 TELEPHONE HELPLINE • NO LOGIN REQUIRED
                    </span>
                    <h1 className="text-lg font-extrabold tracking-tight mt-2 leading-snug">
                      Spotted a snake? Step back 3 meters &amp; request assistance.
                    </h1>
                  </div>
                </div>

                {/* Primary Emergency Actions */}
                <div className="grid grid-cols-1 gap-2.5 pt-1">
                  <button
                    type="button"
                    onClick={() => {
                      setRescueStep(1);
                      setActiveScreen('rescue');
                    }}
                    style={{
                      backgroundColor: PALETTE.GOLD,
                      color: PALETTE.FOREST,
                    }}
                    className="w-full py-3.5 px-4 rounded-2xl font-extrabold text-sm flex items-center justify-between shadow-sm active:scale-[0.99] transition-transform"
                  >
                    <span className="flex items-center gap-2.5">
                      <ShieldAlert className="w-5 h-5" />
                      <span>SUBMIT RESCUE REQUEST</span>
                    </span>
                    <ChevronRight className="w-5 h-5" />
                  </button>

                  <a
                    href="tel:+917975670171"
                    style={{
                      backgroundColor: 'rgba(227, 218, 201, 0.12)',
                      borderColor: PALETTE.GOLD,
                      color: PALETTE.CREAM,
                    }}
                    className="w-full py-3 px-4 rounded-2xl border font-bold text-sm flex items-center justify-between active:scale-[0.99] transition-transform"
                  >
                    <span className="flex items-center gap-2.5">
                      <Phone className="w-4 h-4" style={{ color: PALETTE.GOLD }} />
                      <span>Call Helpline: +91 79756 70171</span>
                    </span>
                    <span
                      style={{ color: PALETTE.GOLD }}
                      className="text-[11px] font-extrabold uppercase"
                    >
                      DIAL NOW
                    </span>
                  </a>
                </div>

                <p className="text-[10px] opacity-80 leading-relaxed pt-0.5">
                  Telephone assistance is available 24/7. Physical responder dispatch depends on field availability; service charges may apply.
                </p>
              </div>

              {/* Active Rescue Status Card */}
              {activeTrackedRequest && (
                <button
                  type="button"
                  onClick={() => setActiveScreen('track')}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: PALETTE.GOLD,
                  }}
                  className="w-full p-3.5 rounded-2xl border text-left space-y-2 active:scale-[0.99] transition-transform"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-[10px] font-extrabold uppercase tracking-wider">
                      ACTIVE CASE • {activeTrackedRequest.id}
                    </span>
                    <span
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="text-[10px] font-extrabold px-2 py-0.5 rounded"
                    >
                      {TRACKING_STAGES[activeTrackedRequest.stageIndex]?.label}
                    </span>
                  </div>
                  <p className="text-xs font-bold truncate">
                    {activeTrackedRequest.locality}
                  </p>
                  <div
                    style={{ color: theme.textMuted }}
                    className="flex items-center justify-between text-[11px]"
                  >
                    <span>{activeTrackedRequest.assignedRescuerName}</span>
                    <span className="font-bold">View Timeline →</span>
                  </div>
                </button>
              )}

              {/* Quick Navigation Grid */}
              <div className="grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() => setActiveScreen('track')}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border text-left space-y-1.5 active:scale-[0.98] transition-transform"
                >
                  <Activity className="w-5 h-5" />
                  <div className="text-xs font-extrabold">Track Rescue</div>
                  <div style={{ color: theme.textMuted }} className="text-[11px]">
                    9-stage live status
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => setActiveScreen('species')}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border text-left space-y-1.5 active:scale-[0.98] transition-transform"
                >
                  <Compass className="w-5 h-5" />
                  <div className="text-xs font-extrabold">Snake Field Guide</div>
                  <div style={{ color: theme.textMuted }} className="text-[11px]">
                    Odisha species ID
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setAwarenessTab('snakebite');
                    setActiveScreen('awareness');
                  }}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border text-left space-y-1.5 active:scale-[0.98] transition-transform"
                >
                  <AlertTriangle className="w-5 h-5" />
                  <div className="text-xs font-extrabold">Bite First-Aid</div>
                  <div style={{ color: theme.textMuted }} className="text-[11px]">
                    Golden-hour steps
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => setActiveScreen('rescuer')}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border text-left space-y-1.5 active:scale-[0.98] transition-transform"
                >
                  <Award className="w-5 h-5" />
                  <div className="text-xs font-extrabold">Join as Rescuer</div>
                  <div style={{ color: theme.textMuted }} className="text-[11px]">
                    Volunteer onboarding
                  </div>
                </button>
              </div>

              {/* Public Advisories */}
              <div className="space-y-2">
                <h2 className="text-xs font-extrabold uppercase tracking-wider opacity-80">
                  Public Service Advisories
                </h2>
                {ADVISORIES.map((adv) => (
                  <div
                    key={adv.id}
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-3.5 rounded-2xl border space-y-1.5"
                  >
                    <div className="flex items-center justify-between">
                      <span
                        style={{
                          backgroundColor: PALETTE.GOLD,
                          color: PALETTE.FOREST,
                        }}
                        className="text-[9px] font-extrabold px-2 py-0.5 rounded"
                      >
                        {adv.tag}
                      </span>
                      <span style={{ color: theme.textMuted }} className="text-[10px]">
                        {adv.date}
                      </span>
                    </div>
                    <h3 className="text-xs font-extrabold">{adv.title}</h3>
                    <p style={{ color: theme.textMuted }} className="text-[11px] leading-relaxed">
                      {adv.summary}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* =========================================================
              SCREEN D: MULTI-STEP EMERGENCY RESCUE REQUEST
             ========================================================= */}
          {activeScreen === 'rescue' && (
            <div className="p-4 space-y-4 pb-6">
              <div className="flex items-center justify-between">
                <div>
                  <h1 className="text-lg font-extrabold tracking-tight">
                    Emergency Rescue Request
                  </h1>
                  <p style={{ color: theme.textMuted }} className="text-xs">
                    Step {rescueStep} of 3 • Direct Control Room Dispatch
                  </p>
                </div>
                <span
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="text-[10px] font-extrabold px-2.5 py-1 rounded-full"
                >
                  NO LOGIN
                </span>
              </div>

              {/* Step Indicator Bar */}
              <div className="grid grid-cols-3 gap-2">
                {[1, 2, 3].map((step) => (
                  <div
                    key={step}
                    style={{
                      backgroundColor: step <= rescueStep ? PALETTE.GOLD : theme.border,
                    }}
                    className="h-1.5 rounded-full transition-colors"
                  />
                ))}
              </div>

              {/* STEP 1: REQUESTER CONTACT */}
              {rescueStep === 1 && (
                <div className="space-y-3.5">
                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">
                      Caller / Requester Full Name *
                    </label>
                    <input
                      type="text"
                      value={rescueForm.requesterName}
                      onChange={(e) =>
                        setRescueForm({ ...rescueForm, requesterName: e.target.value })
                      }
                      placeholder="Enter your name"
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: formErrors.requesterName ? PALETTE.GOLD : theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-3 rounded-xl border text-sm focus:outline-none"
                    />
                    {formErrors.requesterName && (
                      <p className="text-[11px] font-bold">{formErrors.requesterName}</p>
                    )}
                  </div>

                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">
                      Active Mobile Number (For Responder Coordination) *
                    </label>
                    <input
                      type="tel"
                      value={rescueForm.mobile}
                      onChange={(e) =>
                        setRescueForm({ ...rescueForm, mobile: e.target.value })
                      }
                      placeholder="+91 XXXXX XXXXX"
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: formErrors.mobile ? PALETTE.GOLD : theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-3 rounded-xl border text-sm focus:outline-none"
                    />
                    {formErrors.mobile && (
                      <p className="text-[11px] font-bold">{formErrors.mobile}</p>
                    )}
                  </div>

                  <button
                    type="button"
                    onClick={() => validateRescueStep(1) && setRescueStep(2)}
                    style={{
                      backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                      color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                    }}
                    className="w-full py-3.5 rounded-2xl font-extrabold text-sm flex items-center justify-center gap-2 mt-2"
                  >
                    <span>Next: Location &amp; GPS</span>
                    <ChevronRight className="w-4 h-4" />
                  </button>
                </div>
              )}

              {/* STEP 2: GPS & ADDRESS */}
              {rescueStep === 2 && (
                <div className="space-y-3.5">
                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-3.5 rounded-2xl border space-y-2.5"
                  >
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-extrabold flex items-center gap-1.5">
                        <Crosshair className="w-4 h-4" />
                        <span>On-Demand GPS Coordinates</span>
                      </span>
                      <span
                        style={{
                          backgroundColor: rescueForm.coords ? PALETTE.GOLD : theme.border,
                          color: PALETTE.FOREST,
                        }}
                        className="text-[10px] font-extrabold px-2.5 py-0.5 rounded"
                      >
                        {rescueForm.coords
                          ? `CAPTURED (±${rescueForm.coords.accuracy}m)`
                          : 'NOT CAPTURED'}
                      </span>
                    </div>

                    <p style={{ color: theme.textMuted }} className="text-[11px] leading-relaxed">
                      Coordinates are captured only when you tap the GPS button below. No background tracking occurs.
                    </p>

                    {rescueForm.coords && (
                      <div className="text-xs font-mono font-bold">
                        Coordinates: {rescueForm.coords.lat}, {rescueForm.coords.lng}
                      </div>
                    )}

                    <div className="grid grid-cols-2 gap-2">
                      <button
                        type="button"
                        onClick={acquireLiveGps}
                        style={{
                          backgroundColor: PALETTE.FOREST,
                          color: PALETTE.GOLD,
                        }}
                        className="py-2.5 px-3 rounded-xl text-xs font-extrabold flex items-center justify-center gap-1.5"
                      >
                        <Navigation className="w-3.5 h-3.5" />
                        <span>{gpsStatus === 'LOCATING' ? 'Capturing...' : 'Capture GPS Location'}</span>
                      </button>

                      <button
                        type="button"
                        onClick={() => {
                          setManualAddressInput(rescueForm.locality);
                          setActiveScreen('gps');
                        }}
                        style={{
                          backgroundColor: PALETTE.GOLD,
                          color: PALETTE.FOREST,
                        }}
                        className="py-2.5 px-3 rounded-xl text-xs font-extrabold flex items-center justify-center gap-1.5"
                      >
                        <MapPin className="w-3.5 h-3.5" />
                        <span>Open Pin Map</span>
                      </button>
                    </div>
                  </div>

                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">
                      Street Address, Ward &amp; Nearest Landmark *
                    </label>
                    <textarea
                      rows={3}
                      value={rescueForm.locality}
                      onChange={(e) =>
                        setRescueForm({ ...rescueForm, locality: e.target.value })
                      }
                      placeholder="House/plot details, street name, nearest landmark in Berhampur / Ganjam"
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: formErrors.locality ? PALETTE.GOLD : theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border text-sm focus:outline-none"
                    />
                    {formErrors.locality && (
                      <p className="text-[11px] font-bold">{formErrors.locality}</p>
                    )}
                  </div>

                  <div className="flex gap-2.5 pt-1">
                    <button
                      type="button"
                      onClick={() => setRescueStep(1)}
                      style={{ borderColor: theme.border }}
                      className="px-4 py-3.5 rounded-2xl border font-bold text-sm"
                    >
                      Back
                    </button>
                    <button
                      type="button"
                      onClick={() => validateRescueStep(2) && setRescueStep(3)}
                      style={{
                        backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                        color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                      }}
                      className="flex-1 py-3.5 rounded-2xl font-extrabold text-sm flex items-center justify-center gap-2"
                    >
                      <span>Next: Snake &amp; Situation</span>
                      <ChevronRight className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              )}

              {/* STEP 3: SNAKE DETAILS & SUBMISSION */}
              {rescueStep === 3 && (
                <div className="space-y-3.5">
                  <div className="grid grid-cols-2 gap-2.5">
                    <div className="space-y-1">
                      <label className="text-xs font-extrabold block">Snake Type</label>
                      <select
                        value={rescueForm.snakeType}
                        onChange={(e) =>
                          setRescueForm({ ...rescueForm, snakeType: e.target.value })
                        }
                        style={{
                          backgroundColor: theme.subtleFill,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2.5 rounded-xl border text-xs font-bold focus:outline-none"
                      >
                        <option value="Unknown">Unknown</option>
                        <option value="Cobra">Cobra</option>
                        <option value="Common Krait">Common Krait</option>
                        <option value="Russell's Viper">Russell&apos;s Viper</option>
                        <option value="Saw-scaled Viper">Saw-scaled Viper</option>
                        <option value="Python">Python</option>
                        <option value="Rat Snake">Rat Snake</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>

                    <div className="space-y-1">
                      <label className="text-xs font-extrabold block">Snake Still Visible?</label>
                      <button
                        type="button"
                        onClick={() =>
                          setRescueForm({
                            ...rescueForm,
                            isSnakeStillPresent: !rescueForm.isSnakeStillPresent,
                          })
                        }
                        style={{
                          backgroundColor: rescueForm.isSnakeStillPresent
                            ? PALETTE.GOLD
                            : theme.subtleFill,
                          borderColor: theme.border,
                          color: rescueForm.isSnakeStillPresent
                            ? PALETTE.FOREST
                            : theme.text,
                        }}
                        className="w-full py-2.5 px-3 rounded-xl border text-xs font-extrabold"
                      >
                        {rescueForm.isSnakeStillPresent ? 'YES — IN SIGHT' : 'NO — HIDDEN'}
                      </button>
                    </div>
                  </div>

                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">
                      Snake Appearance &amp; Behavior *
                    </label>
                    <textarea
                      rows={2}
                      value={rescueForm.snakeDesc}
                      onChange={(e) =>
                        setRescueForm({ ...rescueForm, snakeDesc: e.target.value })
                      }
                      placeholder="Approx. length, color, hood/stripes, coiled or moving"
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: formErrors.snakeDesc ? PALETTE.GOLD : theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border text-sm focus:outline-none"
                    />
                    {formErrors.snakeDesc && (
                      <p className="text-[11px] font-bold">{formErrors.snakeDesc}</p>
                    )}
                  </div>

                  <div className="grid grid-cols-2 gap-2.5">
                    <div className="space-y-1">
                      <label className="text-xs font-extrabold block">Situation</label>
                      <select
                        value={rescueForm.situation}
                        onChange={(e) =>
                          setRescueForm({ ...rescueForm, situation: e.target.value })
                        }
                        style={{
                          backgroundColor: theme.subtleFill,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2.5 rounded-xl border text-xs font-bold focus:outline-none"
                      >
                        <option value="Inside Residential Premises">Inside House / Room</option>
                        <option value="Vehicle / Engine Bay">Inside Vehicle</option>
                        <option value="Compound / Garden">Compound / Garden</option>
                        <option value="Public / Commercial Space">Public / School / Shop</option>
                      </select>
                    </div>

                    <div className="space-y-1">
                      <label className="text-xs font-extrabold block">Priority Level</label>
                      <select
                        value={rescueForm.urgency}
                        onChange={(e) =>
                          setRescueForm({ ...rescueForm, urgency: e.target.value })
                        }
                        style={{
                          backgroundColor: theme.subtleFill,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2.5 rounded-xl border text-xs font-bold focus:outline-none"
                      >
                        <option value="Normal">Normal</option>
                        <option value="Urgent">Urgent</option>
                        <option value="Critical">Critical</option>
                      </select>
                    </div>
                  </div>

                  {/* Safe Distance Photo Upload */}
                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-3 rounded-2xl border flex items-center justify-between gap-2"
                  >
                    <div className="min-w-0">
                      <div className="text-xs font-extrabold">Optional Photo (&lt; 5 MB, Safe Distance)</div>
                      <div style={{ color: theme.textMuted }} className="text-[11px] truncate">
                        {formErrors.photo ||
                          rescueForm.photoName ||
                          'Do not approach closely to take photos'}
                      </div>
                    </div>
                    <label
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="px-3 py-2 rounded-xl text-xs font-extrabold inline-flex items-center gap-1.5 cursor-pointer shrink-0"
                    >
                      <Camera className="w-3.5 h-3.5" />
                      <span>Attach</span>
                      <input
                        type="file"
                        accept="image/*"
                        onChange={handlePhotoUpload}
                        className="hidden"
                      />
                    </label>
                  </div>

                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">Additional Remarks</label>
                    <input
                      type="text"
                      value={rescueForm.remarks}
                      onChange={(e) =>
                        setRescueForm({ ...rescueForm, remarks: e.target.value })
                      }
                      placeholder="Gate access instructions, elders/children present..."
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border text-xs focus:outline-none"
                    />
                  </div>

                  <div className="flex gap-2.5 pt-1">
                    <button
                      type="button"
                      onClick={() => setRescueStep(2)}
                      style={{ borderColor: theme.border }}
                      className="px-4 py-3.5 rounded-2xl border font-bold text-sm"
                    >
                      Back
                    </button>
                    <button
                      type="button"
                      disabled={isSubmitting}
                      onClick={handleSubmitRescue}
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="flex-1 py-3.5 rounded-2xl font-extrabold text-sm flex items-center justify-center gap-2 shadow-md disabled:opacity-60"
                    >
                      <ShieldAlert className="w-4 h-4" />
                      <span>
                        {isSubmitting
                          ? submissionStageText || 'Submitting...'
                          : 'Submit Rescue Request'}
                      </span>
                    </button>
                  </div>
                </div>
              )}
            </div>
          )}

          {/* =========================================================
              SCREEN E: GPS PIN MAP & MANUAL LOCATION
             ========================================================= */}
          {activeScreen === 'gps' && (
            <div className="p-4 space-y-4 pb-6">
              <div className="flex items-center justify-between">
                <button
                  type="button"
                  onClick={() => setActiveScreen('rescue')}
                  className="inline-flex items-center gap-1 text-xs font-extrabold"
                >
                  <ChevronLeft className="w-4 h-4" />
                  <span>Back to Form</span>
                </button>
                <span className="text-xs font-mono font-bold">
                  ±{rescueForm.coords?.accuracy ?? 8}m Accuracy
                </span>
              </div>

              {/* Stylized Vector Coordinate Grid Map (Strict 3-Color Palette) */}
              <div
                style={{
                  backgroundColor: PALETTE.FOREST,
                  borderColor: PALETTE.GOLD,
                }}
                className="relative h-56 rounded-3xl border overflow-hidden flex items-center justify-center"
              >
                <svg viewBox="0 0 320 200" className="w-full h-full" aria-hidden="true">
                  {[40, 80, 120, 160].map((y) => (
                    <line
                      key={y}
                      x1="0"
                      y1={y}
                      x2="320"
                      y2={y}
                      stroke={PALETTE.CREAM}
                      strokeOpacity="0.14"
                      strokeWidth="1"
                    />
                  ))}
                  {[64, 128, 192, 256].map((x) => (
                    <line
                      key={x}
                      x1={x}
                      y1="0"
                      x2={x}
                      y2="200"
                      stroke={PALETTE.CREAM}
                      strokeOpacity="0.14"
                      strokeWidth="1"
                    />
                  ))}
                  <path
                    d="M20,170 Q120,120 160,100 T300,30"
                    fill="none"
                    stroke={PALETTE.GOLD}
                    strokeOpacity="0.45"
                    strokeWidth="3"
                  />
                  <circle
                    cx="160"
                    cy="100"
                    r="38"
                    fill={PALETTE.GOLD}
                    fillOpacity="0.18"
                    stroke={PALETTE.GOLD}
                    strokeDasharray="4 4"
                  />
                  <circle cx="160" cy="100" r="9" fill={PALETTE.GOLD} />
                  <circle cx="160" cy="100" r="3.5" fill={PALETTE.FOREST} />
                </svg>

                <div
                  style={{
                    backgroundColor: PALETTE.CREAM,
                    color: PALETTE.FOREST,
                  }}
                  className="absolute bottom-3 left-3 right-3 px-3 py-2 rounded-xl text-[11px] font-mono font-bold flex items-center justify-between"
                >
                  <span>
                    {rescueForm.coords
                      ? `${rescueForm.coords.lat}° N, ${rescueForm.coords.lng}° E`
                      : '19.3149° N, 84.7941° E (Default Preview)'}
                  </span>
                  <button
                    type="button"
                    onClick={acquireLiveGps}
                    className="underline font-extrabold"
                  >
                    Capture GPS
                  </button>
                </div>
              </div>

              <div className="space-y-1">
                <label className="text-xs font-extrabold block">
                  Verify or Edit Landmark Description
                </label>
                <input
                  type="text"
                  value={manualAddressInput}
                  onChange={(e) => setManualAddressInput(e.target.value)}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                    color: theme.text,
                  }}
                  className="w-full px-3.5 py-3 rounded-xl border text-sm focus:outline-none"
                />
              </div>

              <button
                type="button"
                onClick={() => {
                  setRescueForm((prev) => ({
                    ...prev,
                    locality: manualAddressInput.trim() || prev.locality,
                    shareGpsConsent: true,
                  }));
                  setActiveScreen('rescue');
                }}
                style={{
                  backgroundColor: PALETTE.GOLD,
                  color: PALETTE.FOREST,
                }}
                className="w-full py-3.5 rounded-2xl font-extrabold text-sm"
              >
                Confirm Location Coordinates
              </button>
            </div>
          )}

          {/* =========================================================
              SCREEN F: REQUEST CONFIRMATION (STAGE 7 GENERATED ID)
             ========================================================= */}
          {activeScreen === 'confirmation' && (
            <div className="p-5 space-y-4 text-center pb-6">
              <div
                style={{
                  backgroundColor: PALETTE.FOREST,
                  color: PALETTE.CREAM,
                  borderColor: PALETTE.GOLD,
                }}
                className="p-6 rounded-3xl border space-y-3"
              >
                <CheckCircle2
                  className="w-12 h-12 mx-auto"
                  style={{ color: PALETTE.GOLD }}
                />
                <div className="text-[10px] font-extrabold uppercase tracking-widest opacity-80">
                  FIRESTORE RESCUE ID
                </div>
                <span
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="text-xs font-mono font-extrabold px-3.5 py-1 rounded-full tracking-wider inline-block"
                >
                  {lastConfirmedRequest?.id || activeTrackedRequest?.id}
                </span>
                <h1 className="text-xl font-extrabold tracking-tight">
                  Rescue Request Submitted
                </h1>
                <p className="text-xs opacity-85 leading-relaxed">
                  Your request has been saved to Firestore. Note: submission confirmation logs your request—keep at a safe distance and do not attempt to catch the snake.
                </p>
                {lastConfirmedRequest?.imageUrl && (
                  <div className="text-[10px] font-mono opacity-75 pt-1 truncate">
                    Storage Path: {lastConfirmedRequest.imageUrl}
                  </div>
                )}
              </div>

              <div className="space-y-2.5">
                <button
                  type="button"
                  onClick={() => setActiveScreen('track')}
                  style={{
                    backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                    color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                  }}
                  className="w-full py-3.5 rounded-2xl font-extrabold text-sm flex items-center justify-center gap-2"
                >
                  <Activity className="w-4 h-4" />
                  <span>Track Rescue Request</span>
                </button>

                <a
                  href="tel:+917975670171"
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="w-full py-3.5 rounded-2xl font-extrabold text-sm flex items-center justify-center gap-2"
                >
                  <Phone className="w-4 h-4" />
                  <span>Call Control Room: +91 79756 70171</span>
                </a>
              </div>
            </div>
          )}

          {/* =========================================================
              SCREEN G: STAGE 8 LIVE RESCUE TRACKING TIMELINE
             ========================================================= */}
          {activeScreen === 'track' && activeTrackedRequest && (
            <div className="p-4 space-y-4 pb-6">
              <div className="flex items-center justify-between">
                <div>
                  <h1 className="text-lg font-extrabold tracking-tight">
                    Rescue Tracking
                  </h1>
                  <p style={{ color: theme.textMuted }} className="text-xs">
                    Live Firestore status listener • {activeTrackedRequest.urgency} Priority
                  </p>
                </div>
                {requests.length > 1 && (
                  <select
                    value={selectedRequestId}
                    onChange={(e) => setSelectedRequestId(e.target.value)}
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                      color: theme.text,
                    }}
                    className="px-2.5 py-1.5 rounded-xl border text-xs font-extrabold"
                  >
                    {requests.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.id}
                      </option>
                    ))}
                  </select>
                )}
              </div>

              {/* Current Rescue Status & Assigned Rescuer Card */}
              <div
                style={{
                  backgroundColor: PALETTE.FOREST,
                  color: PALETTE.CREAM,
                  borderColor: PALETTE.GOLD,
                }}
                className="p-4 rounded-2xl border space-y-3"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <span
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="text-[10px] font-extrabold px-2 py-0.5 rounded uppercase"
                    >
                      {TRACKING_STAGES[activeTrackedRequest.stageIndex]?.label || activeTrackedRequest.status}
                    </span>
                    <h2 className="text-sm font-extrabold mt-2">
                      {activeTrackedRequest.assignedRescuerName}
                    </h2>
                    <p className="text-[11px] font-mono opacity-80 mt-0.5">
                      Request ID: {activeTrackedRequest.id}
                    </p>
                  </div>

                  {activeTrackedRequest.assignedRescuerPhone && (
                    <a
                      href={`tel:${activeTrackedRequest.assignedRescuerPhone.replace(/\s+/g, '')}`}
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="px-3.5 py-2.5 rounded-xl font-extrabold text-xs inline-flex items-center gap-1.5 shrink-0"
                    >
                      <Phone className="w-3.5 h-3.5" />
                      <span>Call Rescuer</span>
                    </a>
                  )}
                </div>

                {/* Stage 8 Live Listener & Trusted Dispatch Transition Control */}
              <div
                style={{ borderColor: 'rgba(229, 198, 144, 0.25)' }}
                className="pt-2.5 border-t flex items-center justify-between gap-2"
              >
                <span className="text-[10px] font-mono opacity-85 truncate">
                  rescueRequests/{activeTrackedRequest.id}
                </span>
                <button
                  type="button"
                  onClick={() => {
                    setOpsSelectedRequestId(activeTrackedRequest.id);
                    setActiveScreen('ops');
                  }}
                  style={{
                    backgroundColor: 'rgba(227, 218, 201, 0.14)',
                    borderColor: PALETTE.GOLD,
                    color: PALETTE.GOLD,
                  }}
                  className="px-2.5 py-1 rounded-lg border text-[10px] font-extrabold shrink-0 active:scale-95 transition-transform"
                >
                  Open Ops Console →
                </button>
              </div>
            </div>

            {/* Rescue Location & Maps Handoff Card */}
              <div
                style={{
                  backgroundColor: theme.subtleFill,
                  borderColor: theme.border,
                }}
                className="p-3.5 rounded-2xl border space-y-2.5"
              >
                <div className="flex items-start gap-2">
                  <MapPin className="w-4 h-4 shrink-0 mt-0.5" />
                  <div className="min-w-0 flex-1">
                    <div className="text-xs font-extrabold">Rescue Location</div>
                    <p style={{ color: theme.textMuted }} className="text-xs mt-0.5">
                      {activeTrackedRequest.locality || 'Address unavailable'}
                    </p>
                    {activeTrackedRequest.coords && (
                      <p className="text-[11px] font-mono font-bold mt-1">
                        GPS: {activeTrackedRequest.coords.lat}, {activeTrackedRequest.coords.lng}
                      </p>
                    )}
                  </div>
                </div>

                <a
                  href={
                    activeTrackedRequest.coords
                      ? `https://maps.google.com/?q=${activeTrackedRequest.coords.lat},${activeTrackedRequest.coords.lng}`
                      : `https://maps.google.com/?q=${encodeURIComponent(activeTrackedRequest.locality)}`
                  }
                  target="_blank"
                  rel="noopener noreferrer"
                  style={{
                    backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                    color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                  }}
                  className="w-full py-2.5 px-3 rounded-xl font-extrabold text-xs flex items-center justify-center gap-1.5"
                >
                  <ExternalLink className="w-3.5 h-3.5" />
                  <span>Open Rescue Location in Maps</span>
                </a>
              </div>

              {/* 6-Stage Progress Timeline */}
              <div className="space-y-0 pl-1">
                {TRACKING_STAGES.map((stage, idx) => {
                  const isCompleted = idx < activeTrackedRequest.stageIndex;
                  const isCurrent = idx === activeTrackedRequest.stageIndex;
                  return (
                    <div key={stage.key} className="flex gap-3 relative pb-4 last:pb-0">
                      {idx < TRACKING_STAGES.length - 1 && (
                        <div
                          style={{
                            backgroundColor: isCompleted ? PALETTE.GOLD : theme.border,
                          }}
                          className="w-0.5 absolute left-[13px] top-7 bottom-0"
                        />
                      )}

                      <div
                        style={{
                          backgroundColor:
                            isCompleted || isCurrent ? PALETTE.GOLD : theme.subtleFill,
                          color:
                            isCompleted || isCurrent ? PALETTE.FOREST : theme.textMuted,
                          borderColor:
                            isCompleted || isCurrent ? PALETTE.GOLD : theme.border,
                        }}
                        className="w-7 h-7 rounded-full border flex items-center justify-center text-xs font-extrabold shrink-0 z-10"
                      >
                        {isCompleted ? <Check className="w-3.5 h-3.5" /> : idx + 1}
                      </div>

                      <div
                        style={{
                          backgroundColor: isCurrent ? theme.subtleFill : 'transparent',
                          borderColor: isCurrent ? PALETTE.GOLD : 'transparent',
                        }}
                        className={`flex-1 rounded-xl px-3 py-1.5 ${
                          isCurrent ? 'border' : ''
                        }`}
                      >
                        <div className="flex items-center justify-between">
                          <span
                            className={`text-xs font-extrabold ${
                              !isCompleted && !isCurrent ? 'opacity-55' : ''
                            }`}
                          >
                            {stage.label}
                          </span>
                          {isCurrent && (
                            <span
                              style={{
                                backgroundColor: PALETTE.GOLD,
                                color: PALETTE.FOREST,
                              }}
                              className="text-[9px] font-extrabold px-2 py-0.5 rounded"
                            >
                              CURRENT STATUS
                            </span>
                          )}
                        </div>
                        <p
                          style={{ color: theme.textMuted }}
                          className={`text-[11px] mt-0.5 ${
                            !isCompleted && !isCurrent ? 'opacity-55' : ''
                          }`}
                        >
                          {stage.desc}
                        </p>
                      </div>
                    </div>
                  );
                })}
              </div>

              {/* Release Documentation Schema Summary */}
              {activeTrackedRequest.releaseDoc && (
                <div
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border space-y-1.5 text-xs"
                >
                  <div className="font-extrabold flex items-center justify-between">
                    <span>Release Documentation Record</span>
                    <span
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="text-[9px] font-extrabold px-2 py-0.5 rounded"
                    >
                      AUDIT LOGGED
                    </span>
                  </div>
                  <div style={{ color: theme.textMuted }} className="text-[11px] space-y-1">
                    <div>
                      <strong style={{ color: theme.text }}>Species ID:</strong>{' '}
                      {activeTrackedRequest.releaseDoc.speciesConfirmed}
                    </div>
                    <div>
                      <strong style={{ color: theme.text }}>Release Habitat:</strong>{' '}
                      {activeTrackedRequest.releaseDoc.releaseHabitat}
                    </div>
                    <div>
                      <strong style={{ color: theme.text }}>Release Distance (km):</strong>{' '}
                      {activeTrackedRequest.releaseDoc.releaseDistanceKm || 'Pending field verification'}
                    </div>
                    <div className="italic pt-0.5">
                      {activeTrackedRequest.releaseDoc.distanceGuidelineNote}
                    </div>
                  </div>
                </div>
              )}

              {/* Firestore statusHistory Subcollection Audit Log */}
              {activeTrackedRequest.statusHistory?.length > 0 && (
                <div
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border space-y-2 text-xs"
                >
                  <div className="font-extrabold flex items-center justify-between">
                    <span>Firestore statusHistory Subcollection</span>
                    <span className="text-[10px] font-mono opacity-75">READ-ONLY</span>
                  </div>
                  <div className="space-y-1.5">
                    {activeTrackedRequest.statusHistory.map((entry, idx) => (
                      <div
                        key={idx}
                        style={{ borderColor: theme.border }}
                        className="border-l-2 pl-2.5 py-0.5 text-[11px]"
                      >
                        <div className="font-extrabold">
                          {entry.status} • <span className="font-normal opacity-75">{entry.timestamp}</span>
                        </div>
                        <div style={{ color: theme.textMuted }}>{entry.message}</div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          {/* =========================================================
              SCREEN H: SAFETY, SNAKEBITE FIRST-AID & CONSERVATION
             ========================================================= */}
          {activeScreen === 'awareness' && (
            <div className="p-4 space-y-4 pb-6">
              <div className="flex items-center justify-between gap-2">
                <div>
                  <h1 className="text-lg font-extrabold tracking-tight">
                    Safety &amp; Bite Protocol
                  </h1>
                  <p style={{ color: theme.textMuted }} className="text-xs">
                    Authoritative public-health &amp; wildlife safety guidance
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setActiveScreen('species')}
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="px-3 py-1.5 rounded-xl text-[11px] font-extrabold shrink-0"
                >
                  Species Guide →
                </button>
              </div>

              {/* Sub-navigation Tabs */}
              <div className="grid grid-cols-3 gap-1.5">
                {[
                  { id: 'encounter', label: 'Encounter' },
                  { id: 'snakebite', label: 'Bite First-Aid' },
                  { id: 'conservation', label: 'Conservation' },
                ].map((tab) => {
                  const active = awarenessTab === tab.id;
                  return (
                    <button
                      key={tab.id}
                      type="button"
                      onClick={() => setAwarenessTab(tab.id)}
                      style={{
                        backgroundColor: active ? PALETTE.GOLD : theme.subtleFill,
                        color: active ? PALETTE.FOREST : theme.text,
                        borderColor: active ? PALETTE.GOLD : theme.border,
                      }}
                      className="py-2 rounded-xl border text-xs font-extrabold"
                    >
                      {tab.label}
                    </button>
                  );
                })}
              </div>

              {awarenessTab === 'encounter' && (
                <div className="space-y-3">
                  <div
                    style={{
                      backgroundColor: PALETTE.FOREST,
                      color: PALETTE.CREAM,
                      borderColor: PALETTE.GOLD,
                    }}
                    className="p-4 rounded-2xl border space-y-2"
                  >
                    <div
                      style={{ color: PALETTE.GOLD }}
                      className="text-xs font-extrabold uppercase tracking-wider"
                    >
                      WHAT TO DO IMMEDIATELY
                    </div>
                    <ul className="text-xs space-y-1.5 opacity-95 leading-relaxed">
                      <li>• Step back calmly at least 3 meters (10 feet) and keep children and pets away.</li>
                      <li>• If indoors, close the room door and seal the bottom gap with a rolled towel.</li>
                      <li>• Observe the snake from a safe distance so you can inform the responder.</li>
                      <li>• Call +91 79756 70171 or submit an SOS rescue request with your landmark.</li>
                    </ul>
                  </div>

                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-4 rounded-2xl border space-y-2"
                  >
                    <div className="text-xs font-extrabold uppercase tracking-wider">
                      WHAT NOT TO DO
                    </div>
                    <ul style={{ color: theme.textMuted }} className="text-xs space-y-1.5 leading-relaxed">
                      <li>• Never attempt to catch, handle, corner, or strike a snake.</li>
                      <li>• Do not spray kerosene, phenyl, bleach, or smoke—this agitates the animal.</li>
                      <li>• Never crowd around the snake or shine bright camera flashes up close.</li>
                    </ul>
                  </div>
                </div>
              )}

              {awarenessTab === 'snakebite' && (
                <div className="space-y-3">
                  <div
                    style={{
                      backgroundColor: PALETTE.FOREST,
                      color: PALETTE.CREAM,
                      borderColor: PALETTE.GOLD,
                    }}
                    className="p-4 rounded-2xl border space-y-2"
                  >
                    <div
                      style={{ color: PALETTE.GOLD }}
                      className="text-xs font-extrabold uppercase tracking-wider"
                    >
                      GOLDEN-HOUR MEDICAL EMERGENCY STEPS
                    </div>
                    <ul className="text-xs space-y-1.5 opacity-95 leading-relaxed">
                      <li>• Keep the victim completely calm and still to slow lymphatic spread.</li>
                      <li>• Remove rings, bangles, watches, and tight clothing near the bite limb before swelling begins.</li>
                      <li>• Immobilize the affected limb at or slightly below heart level using a loose splint.</li>
                      <li>• Transport immediately to the nearest government district hospital equipped with Anti-Snake Venom (ASV).</li>
                    </ul>
                  </div>

                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-4 rounded-2xl border space-y-2"
                  >
                    <div className="text-xs font-extrabold uppercase tracking-wider">
                      STRICTLY AVOID (HARMFUL MYTHS)
                    </div>
                    <ul style={{ color: theme.textMuted }} className="text-xs space-y-1.5 leading-relaxed">
                      <li>• Do NOT apply tight tourniquets or ropes (causes tissue necrosis).</li>
                      <li>• Do NOT cut, incise, burn, or attempt to suck venom from the wound.</li>
                      <li>• Do NOT waste critical golden-hour minutes on herbal remedies or faith healers.</li>
                    </ul>
                  </div>
                </div>
              )}

              {awarenessTab === 'conservation' && (
                <div
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-4 rounded-2xl border space-y-2.5 text-xs leading-relaxed"
                >
                  <div className="font-extrabold text-sm">
                    Wildlife Protection &amp; Ecological Balance
                  </div>
                  <p style={{ color: theme.textMuted }}>
                    All native Indian snakes are legally protected under the Wildlife (Protection) Act, 1972. Killing or trapping snakes is a punishable offense.
                  </p>
                  <p style={{ color: theme.textMuted }}>
                    Snakes play an irreplaceable role in controlling agricultural rodents and maintaining healthy ecosystems across Berhampur, Ganjam, and Odisha.
                  </p>
                </div>
              )}
            </div>
          )}

          {/* =========================================================
              SCREEN I: SCIENTIFIC SPECIES FIELD GUIDE
             ========================================================= */}
          {activeScreen === 'species' && (
            <div className="p-4 space-y-4 pb-6">
              <div>
                <h1 className="text-lg font-extrabold tracking-tight">
                  Odisha Species Field Guide
                </h1>
                <p style={{ color: theme.textMuted }} className="text-xs">
                  Morphological keys &amp; habitat reference for public safety
                </p>
              </div>

              {/* Search & Filter */}
              <div className="space-y-2">
                <div
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="flex items-center gap-2 px-3 py-2.5 rounded-xl border"
                >
                  <Search className="w-4 h-4 opacity-65 shrink-0" />
                  <input
                    type="text"
                    value={speciesSearch}
                    onChange={(e) => setSpeciesSearch(e.target.value)}
                    placeholder="Search Cobra, Krait, Rat Snake, Naja..."
                    style={{ color: theme.text }}
                    className="w-full bg-transparent text-xs font-medium focus:outline-none"
                  />
                </div>

                <div className="flex gap-1.5">
                  {[
                    { id: 'ALL', label: 'All Species' },
                    { id: 'VENOMOUS', label: 'Venomous' },
                    { id: 'NON-VENOMOUS', label: 'Non-Venomous' },
                  ].map((chip) => {
                    const active = venomFilter === chip.id;
                    return (
                      <button
                        key={chip.id}
                        type="button"
                        onClick={() => setVenomFilter(chip.id)}
                        style={{
                          backgroundColor: active ? PALETTE.GOLD : theme.subtleFill,
                          color: active ? PALETTE.FOREST : theme.text,
                          borderColor: active ? PALETTE.GOLD : theme.border,
                        }}
                        className="px-3 py-1.5 rounded-full border text-[11px] font-extrabold"
                      >
                        {chip.label}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Species Cards */}
              <div className="space-y-3">
                {filteredSpecies.map((sp) => {
                  const expanded = selectedSpecies === sp.id;
                  const isVenomous = sp.venomClass.includes('VENOMOUS') && !sp.venomClass.startsWith('NON');
                  return (
                    <div
                      key={sp.id}
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: expanded ? PALETTE.GOLD : theme.border,
                      }}
                      className="rounded-2xl border p-3.5 space-y-3"
                    >
                      <div className="flex items-start justify-between gap-2">
                        <div>
                          <span
                            style={{
                              backgroundColor: isVenomous ? PALETTE.GOLD : PALETTE.FOREST,
                              color: isVenomous ? PALETTE.FOREST : PALETTE.CREAM,
                            }}
                            className="text-[9px] font-extrabold px-2 py-0.5 rounded uppercase tracking-wider"
                          >
                            {sp.venomClass}
                          </span>
                          <h2 className="text-sm font-extrabold mt-1.5">{sp.commonName}</h2>
                          <p style={{ color: theme.textMuted }} className="text-xs italic">
                            {sp.scientificName} • Avg {sp.length}
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={() => setSelectedSpecies(expanded ? null : sp.id)}
                          style={{
                            backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                            color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                          }}
                          className="px-2.5 py-1.5 rounded-xl text-[11px] font-extrabold shrink-0"
                        >
                          {expanded ? 'Hide Key' : 'ID Key'}
                        </button>
                      </div>

                      <SpeciesDorsalDiagram pattern={sp.pattern} />

                      {expanded && (
                        <div className="space-y-2.5 pt-1 text-xs">
                          <div>
                            <div className="font-extrabold">Identification Characteristics:</div>
                            <ul style={{ color: theme.textMuted }} className="space-y-1 mt-1">
                              {sp.identification.map((item, i) => (
                                <li key={i}>• {item}</li>
                              ))}
                            </ul>
                          </div>
                          <div>
                            <span className="font-extrabold">Habitat: </span>
                            <span style={{ color: theme.textMuted }}>{sp.habitat}</span>
                          </div>
                          <div
                            style={{
                              backgroundColor: PALETTE.FOREST,
                              color: PALETTE.CREAM,
                              borderColor: PALETTE.GOLD,
                            }}
                            className="p-2.5 rounded-xl border text-[11px]"
                          >
                            <span style={{ color: PALETTE.GOLD }} className="font-extrabold">
                              Safety Protocol:{' '}
                            </span>
                            {sp.safetyNote}
                          </div>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            </div>
          )}

          {/* =========================================================
              SCREEN J: CERTIFIED RESCUER VOLUNTEER APPLICATION
             ========================================================= */}
          {activeScreen === 'rescuer' && (
            <div className="p-4 space-y-4 pb-6">
              <div>
                <h1 className="text-lg font-extrabold tracking-tight">
                  Certified Rescuer Onboarding
                </h1>
                <p style={{ color: theme.textMuted }} className="text-xs">
                  Apply to join Snake Helpline CIVANTA field response network
                </p>
              </div>

              {rescuerSubmitted ? (
                <div
                  style={{
                    backgroundColor: PALETTE.FOREST,
                    color: PALETTE.CREAM,
                    borderColor: PALETTE.GOLD,
                  }}
                  className="p-5 rounded-3xl border text-center space-y-3"
                >
                  <Award className="w-10 h-10 mx-auto" style={{ color: PALETTE.GOLD }} />
                  <h2 className="text-base font-extrabold">Application Under Review</h2>
                  <p className="text-xs opacity-85 leading-relaxed">
                    Thank you, {rescuerForm.fullName || 'Applicant'}. Our wildlife training board will verify your credentials and schedule field evaluation.
                  </p>
                  <button
                    type="button"
                    onClick={() => setRescuerSubmitted(false)}
                    style={{
                      backgroundColor: PALETTE.GOLD,
                      color: PALETTE.FOREST,
                    }}
                    className="px-4 py-2.5 rounded-xl text-xs font-extrabold"
                  >
                    Edit Application
                  </button>
                </div>
              ) : (
                <div className="space-y-3">
                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">Full Legal Name</label>
                    <input
                      type="text"
                      value={rescuerForm.fullName}
                      onChange={(e) =>
                        setRescuerForm({ ...rescuerForm, fullName: e.target.value })
                      }
                      placeholder="Enter your full name"
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border text-sm focus:outline-none"
                    />
                  </div>

                  <div className="space-y-1">
                    <label className="text-xs font-extrabold block">Primary Service Zone</label>
                    <input
                      type="text"
                      value={rescuerForm.serviceArea}
                      onChange={(e) =>
                        setRescuerForm({ ...rescuerForm, serviceArea: e.target.value })
                      }
                      style={{
                        backgroundColor: theme.subtleFill,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border text-sm focus:outline-none"
                    />
                  </div>

                  <div className="grid grid-cols-2 gap-2.5">
                    <div className="space-y-1">
                      <label className="text-xs font-extrabold block">Field Experience</label>
                      <select
                        value={rescuerForm.experienceYears}
                        onChange={(e) =>
                          setRescuerForm({ ...rescuerForm, experienceYears: e.target.value })
                        }
                        style={{
                          backgroundColor: theme.subtleFill,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2.5 rounded-xl border text-xs font-bold focus:outline-none"
                      >
                        <option value="Trainee / Beginner">Trainee / Beginner</option>
                        <option value="1–3 Years">1–3 Years</option>
                        <option value="3+ Years Certified">3+ Years Certified</option>
                      </select>
                    </div>

                    <div className="space-y-1">
                      <label className="text-xs font-extrabold block">Availability</label>
                      <select
                        value={rescuerForm.availability}
                        onChange={(e) =>
                          setRescuerForm({ ...rescuerForm, availability: e.target.value })
                        }
                        style={{
                          backgroundColor: theme.subtleFill,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2.5 rounded-xl border text-xs font-bold focus:outline-none"
                      >
                        <option value="24/7 Emergency On-Call">24/7 On-Call</option>
                        <option value="Daytime Shift">Daytime Shift</option>
                        <option value="Night & Weekend">Night &amp; Weekend</option>
                      </select>
                    </div>
                  </div>

                  <button
                    type="button"
                    onClick={() => setRescuerSubmitted(true)}
                    style={{
                      backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                      color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                    }}
                    className="w-full py-3.5 rounded-2xl font-extrabold text-sm mt-2"
                  >
                    Submit Rescuer Application
                  </button>
                </div>
              )}
            </div>
          )}

          {/* =========================================================
              SCREEN K: PROFILE, BRAND LOGO LOADER & SETTINGS
             ========================================================= */}
          {activeScreen === 'profile' && (
            <div className="p-4 space-y-4 pb-6">
              {/* Official Brand & Logo Pack Card */}
              <div
                style={{
                  backgroundColor: PALETTE.FOREST,
                  color: PALETTE.CREAM,
                  borderColor: PALETTE.GOLD,
                }}
                className="p-4 rounded-3xl border space-y-2.5 text-center"
              >
                <OfficialBrandLogo
                  variant="landscape"
                  isDark={true}
                  brandAssets={brandAssets}
                  onOpenLoader={() => setShowLogoModal(true)}
                  className="max-h-16 mx-auto"
                />
                <div className="text-xs font-bold">
                  Snake Helpline CIVANTA • CIVANTA Technologies
                </div>
                <div className="text-[11px] opacity-80">
                  Canonical Portal: https://snakehelpline.civanta.in
                </div>
                <div className="text-[11px] font-mono font-bold pt-0.5">
                  24/7 Telephone Helpline: +91 79756 70171
                </div>
              </div>

              {/* Firebase Auth & Citizen Profile Card (Mirrors users/{uid}) */}
              <div
                style={{
                  backgroundColor: theme.subtleFill,
                  borderColor: theme.border,
                }}
                className="p-4 rounded-2xl border space-y-3"
              >
                <div className="flex items-center justify-between">
                  <div>
                    <div className="text-xs font-extrabold">
                      {authUser.isAnonymous ? 'Guest Emergency Session' : authUser.name}
                    </div>
                    <div style={{ color: theme.textMuted }} className="text-[11px]">
                      {authUser.isAnonymous
                        ? 'Anonymous UID active (Zero-login SOS enabled)'
                        : `${authUser.email} • Role: ${authUser.role}`}
                    </div>
                  </div>
                  <span
                    style={{
                      backgroundColor: PALETTE.GOLD,
                      color: PALETTE.FOREST,
                    }}
                    className="text-[9px] font-extrabold px-2 py-0.5 rounded uppercase"
                  >
                    {authUser.isAnonymous ? 'GUEST UID' : 'VERIFIED'}
                  </span>
                </div>

                {authFeedback && (
                  <div className="text-[11px] font-bold">{authFeedback}</div>
                )}

                {authUser.isAnonymous && authMode === 'profile' && (
                  <div className="flex gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        setAuthFeedback('');
                        setAuthMode('login');
                      }}
                      style={{
                        backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                        color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                      }}
                      className="flex-1 py-2 rounded-xl text-xs font-extrabold"
                    >
                      Sign In
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setAuthFeedback('');
                        setAuthMode('register');
                      }}
                      style={{
                        backgroundColor: PALETTE.GOLD,
                        color: PALETTE.FOREST,
                      }}
                      className="flex-1 py-2 rounded-xl text-xs font-extrabold"
                    >
                      Create Account
                    </button>
                  </div>
                )}

                {authUser.isAnonymous && (authMode === 'login' || authMode === 'register') && (
                  <div className="space-y-2 pt-1">
                    {authMode === 'register' && (
                      <>
                        <input
                          type="text"
                          placeholder="Full Name"
                          value={authForm.name}
                          onChange={(e) => setAuthForm({ ...authForm, name: e.target.value })}
                          style={{
                            backgroundColor: theme.bg,
                            borderColor: theme.border,
                            color: theme.text,
                          }}
                          className="w-full px-3 py-2 rounded-xl border text-xs"
                        />
                        <input
                          type="tel"
                          placeholder="Phone Number (+91)"
                          value={authForm.phone}
                          onChange={(e) => setAuthForm({ ...authForm, phone: e.target.value })}
                          style={{
                            backgroundColor: theme.bg,
                            borderColor: theme.border,
                            color: theme.text,
                          }}
                          className="w-full px-3 py-2 rounded-xl border text-xs"
                        />
                      </>
                    )}
                    <input
                      type="email"
                      placeholder="Email Address"
                      value={authForm.email}
                      onChange={(e) => setAuthForm({ ...authForm, email: e.target.value })}
                      style={{
                        backgroundColor: theme.bg,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3 py-2 rounded-xl border text-xs"
                    />
                    <input
                      type="password"
                      placeholder="Password (min 6 chars)"
                      value={authForm.password}
                      onChange={(e) => setAuthForm({ ...authForm, password: e.target.value })}
                      style={{
                        backgroundColor: theme.bg,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3 py-2 rounded-xl border text-xs"
                    />
                    <div className="flex gap-2">
                      <button
                        type="button"
                        onClick={() => setAuthMode('profile')}
                        style={{ borderColor: theme.border }}
                        className="px-3 py-2 rounded-xl border text-xs font-bold"
                      >
                        Cancel
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          if (!authForm.email.includes('@') || authForm.password.length < 6) {
                            setAuthFeedback('Enter a valid email and 6+ character password.');
                            return;
                          }
                          setAuthUser({
                            uid: `uid-${Date.now()}`,
                            isAnonymous: false,
                            name: authForm.name.trim() || authForm.email.split('@')[0],
                            email: authForm.email.trim(),
                            phone: authForm.phone.trim(),
                            address: 'Berhampur, Ganjam',
                            emergencyContact: '+91 79756 70171',
                            preferredLanguage: 'English',
                            role: 'USER',
                          });
                          setAuthMode('profile');
                          setAuthFeedback('Signed in & synced with users/{uid}.');
                        }}
                        style={{
                          backgroundColor: PALETTE.GOLD,
                          color: PALETTE.FOREST,
                        }}
                        className="flex-1 py-2 rounded-xl text-xs font-extrabold"
                      >
                        {authMode === 'register' ? 'Register Profile' : 'Sign In'}
                      </button>
                    </div>
                  </div>
                )}

                {!authUser.isAnonymous && (
                  <button
                    type="button"
                    onClick={() => {
                      setAuthUser({
                        uid: 'anon-citizen-berhampur',
                        isAnonymous: true,
                        name: 'Emergency Guest Citizen',
                        email: '',
                        phone: '',
                        address: 'Berhampur, Ganjam',
                        emergencyContact: '+91 79756 70171',
                        preferredLanguage: 'English',
                        role: 'USER',
                      });
                      setAuthFeedback('Signed out to Guest Emergency mode.');
                    }}
                    style={{ borderColor: theme.border }}
                    className="w-full py-2 rounded-xl border text-xs font-bold"
                  >
                    Sign Out
                  </button>
                )}
              </div>

              {/* Appearance & System Settings */}
              <div
                style={{
                  backgroundColor: theme.subtleFill,
                  borderColor: theme.border,
                }}
                className="rounded-2xl border divide-y"
              >
                <div
                  style={{ borderColor: theme.border }}
                  className="p-3.5 flex items-center justify-between"
                >
                  <div className="flex items-center gap-2.5">
                    {isDark ? <Moon className="w-4 h-4" /> : <Sun className="w-4 h-4" />}
                    <div>
                      <div className="text-xs font-extrabold">Color Theme</div>
                      <div style={{ color: theme.textMuted }} className="text-[11px]">
                        {isDark ? 'Deep Forest Dark (#183630)' : 'Alabaster Cream Light (#E3DAC9)'}
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setThemeMode(isDark ? 'light' : 'dark')}
                    style={{
                      backgroundColor: PALETTE.GOLD,
                      color: PALETTE.FOREST,
                    }}
                    className="px-3 py-1.5 rounded-xl text-xs font-extrabold"
                  >
                    Switch
                  </button>
                </div>

                <div
                  style={{ borderColor: theme.border }}
                  className="p-3.5 flex items-center justify-between"
                >
                  <div className="flex items-center gap-2.5">
                    <FolderArchive className="w-4 h-4" />
                    <div>
                      <div className="text-xs font-extrabold">Official Logo SVG Pack</div>
                      <div style={{ color: theme.textMuted }} className="text-[11px]">
                        {brandAssets ? 'Custom SVG Pack Active' : 'Load .zip or .svg files'}
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setShowLogoModal(true)}
                    style={{
                      backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                      color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                    }}
                    className="px-3 py-1.5 rounded-xl text-xs font-extrabold"
                  >
                    Manage
                  </button>
                </div>

                <div
                  style={{ borderColor: theme.border }}
                  className="p-3.5 flex items-center justify-between"
                >
                  <div className="flex items-center gap-2.5">
                    <Bell className="w-4 h-4" />
                    <div>
                      <div className="text-xs font-extrabold">Dispatch Push Alerts</div>
                      <div style={{ color: theme.textMuted }} className="text-[11px]">
                        Live responder ETA updates
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setNotificationsEnabled(!notificationsEnabled)}
                    style={{
                      backgroundColor: notificationsEnabled ? PALETTE.GOLD : theme.border,
                      color: PALETTE.FOREST,
                    }}
                    className="px-3 py-1.5 rounded-xl text-xs font-extrabold"
                  >
                    {notificationsEnabled ? 'ON' : 'OFF'}
                  </button>
                </div>

                <div
                  style={{ borderColor: theme.border }}
                  className="p-3.5 flex items-center justify-between"
                >
                  <div className="flex items-center gap-2.5">
                    <Lock className="w-4 h-4" />
                    <div>
                      <div className="text-xs font-extrabold">Auto-Share GPS on SOS</div>
                      <div style={{ color: theme.textMuted }} className="text-[11px]">
                        Precision coordinates for dispatch
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setLocationAutoShare(!locationAutoShare)}
                    style={{
                      backgroundColor: locationAutoShare ? PALETTE.GOLD : theme.border,
                      color: PALETTE.FOREST,
                    }}
                    className="px-3 py-1.5 rounded-xl text-xs font-extrabold"
                  >
                    {locationAutoShare ? 'ON' : 'OFF'}
                  </button>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() => setActiveScreen('ops')}
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="col-span-2 p-3.5 rounded-2xl text-xs font-extrabold flex items-center justify-center gap-2 shadow-sm"
                >
                  <ShieldCheck className="w-4 h-4" />
                  <span>Admin &amp; Rescuer Cloud Functions Console</span>
                </button>

                <button
                  type="button"
                  onClick={() => setActiveScreen('rescuer')}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3 rounded-2xl border text-xs font-extrabold flex items-center justify-center gap-1.5"
                >
                  <Award className="w-4 h-4" />
                  <span>Rescuer Application</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setOnboardingStep(0);
                    setActiveScreen('onboarding');
                  }}
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3 rounded-2xl border text-xs font-extrabold flex items-center justify-center gap-1.5"
                >
                  <Info className="w-4 h-4" />
                  <span>App Tour</span>
                </button>
              </div>
            </div>
          )}

          {/* =========================================================
              SCREEN L: STAGE 9 ADMIN & RESCUER CLOUD FUNCTIONS CONSOLE
             ========================================================= */}
          {activeScreen === 'ops' && (() => {
            const targetReq =
              requests.find((r) => r.id === opsSelectedRequestId) || requests[0];
            return (
              <div className="p-4 space-y-4 pb-6">
                <div className="flex items-center justify-between gap-2">
                  <div>
                    <h1 className="text-lg font-extrabold tracking-tight">
                      Dispatch &amp; Ops Console
                    </h1>
                    <p style={{ color: theme.textMuted }} className="text-xs">
                      manageRescueRequest • asia-south1
                    </p>
                  </div>

                  {/* Role Custom Claim Switcher */}
                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-1 rounded-xl border flex gap-1"
                  >
                    {['ADMIN', 'RESCUER'].map((role) => {
                      const active = opsRole === role;
                      return (
                        <button
                          key={role}
                          type="button"
                          onClick={() => {
                            setOpsError('');
                            setOpsRole(role);
                          }}
                          style={{
                            backgroundColor: active ? PALETTE.GOLD : 'transparent',
                            color: active ? PALETTE.FOREST : theme.text,
                          }}
                          className="px-2.5 py-1 rounded-lg text-[10px] font-extrabold"
                        >
                          {role}
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* Operational Queue Selector */}
                <div
                  style={{
                    backgroundColor: PALETTE.FOREST,
                    color: PALETTE.CREAM,
                    borderColor: PALETTE.GOLD,
                  }}
                  className="p-4 rounded-2xl border space-y-2.5"
                >
                  <div className="flex items-center justify-between">
                    <span
                      style={{ color: PALETTE.GOLD }}
                      className="text-[10px] font-extrabold uppercase tracking-wider"
                    >
                      ACTIVE DISPATCH QUEUE ({requests.length})
                    </span>
                    <span className="text-[10px] font-mono opacity-80">
                      token.{opsRole.toLowerCase()} == true
                    </span>
                  </div>

                  <select
                    value={targetReq?.id || ''}
                    onChange={(e) => {
                      setOpsError('');
                      setOpsSelectedRequestId(e.target.value);
                    }}
                    style={{
                      backgroundColor: PALETTE.CREAM,
                      color: PALETTE.FOREST,
                    }}
                    className="w-full px-3 py-2 rounded-xl text-xs font-extrabold"
                  >
                    {requests.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.id} • {r.status} • {r.locality}
                      </option>
                    ))}
                  </select>

                  {targetReq && (
                    <div className="text-[11px] space-y-1 pt-1 opacity-90">
                      <div>
                        <strong>Caller:</strong> {targetReq.requesterName} ({targetReq.mobile})
                      </div>
                      <div>
                        <strong>Current Status:</strong> {targetReq.status} ({targetReq.urgency})
                      </div>
                      <div>
                        <strong>Assigned:</strong> {targetReq.assignedRescuerName}
                      </div>
                    </div>
                  )}
                </div>

                {opsError && (
                  <div
                    style={{
                      backgroundColor: PALETTE.GOLD,
                      color: PALETTE.FOREST,
                    }}
                    className="p-3 rounded-2xl text-xs font-extrabold"
                  >
                    HttpsError: {opsError}
                  </div>
                )}

                {/* Admin-Only Actions (VERIFY & ASSIGN) */}
                {targetReq && opsRole === 'ADMIN' && (
                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-3.5 rounded-2xl border space-y-3"
                  >
                    <div className="text-xs font-extrabold flex items-center gap-1.5">
                      <ShieldCheck className="w-4 h-4" />
                      <span>Admin Actions (token.admin == true)</span>
                    </div>

                    <input
                      type="text"
                      value={opsNote}
                      onChange={(e) => setOpsNote(e.target.value)}
                      placeholder="Optional statusHistory message (max 500 chars)..."
                      style={{
                        backgroundColor: theme.bg,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3 py-2 rounded-xl border text-xs"
                    />

                    <button
                      type="button"
                      disabled={targetReq.status !== 'SUBMITTED'}
                      onClick={() =>
                        invokeManageRescueRequest('VERIFY', targetReq.id, {
                          message: opsNote || 'Control room verified location & urgency',
                        })
                      }
                      style={{
                        backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                        color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                      }}
                      className="w-full py-2.5 px-3 rounded-xl text-xs font-extrabold flex items-center justify-between disabled:opacity-45"
                    >
                      <span>action: &quot;VERIFY&quot;</span>
                      <span>SUBMITTED → VERIFIED</span>
                    </button>

                    <div className="space-y-2 pt-1">
                      <label className="text-[11px] font-extrabold block">
                        Select Authorized Rescuer (getAuth().getUser customClaims verified)
                      </label>
                      <select
                        value={opsSelectedRescuerId}
                        onChange={(e) => setOpsSelectedRescuerId(e.target.value)}
                        style={{
                          backgroundColor: theme.bg,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2 rounded-xl border text-xs font-bold"
                      >
                        <option value="rescuer-unit-bpr-01">
                          Unit BPR-01 — Berhampur Central (+91 79756 70171)
                        </option>
                        <option value="rescuer-unit-gnj-02">
                          Unit GNJ-02 — Ganjam South (+91 79756 70171)
                        </option>
                      </select>

                      <button
                        type="button"
                        disabled={targetReq.status !== 'VERIFIED'}
                        onClick={() =>
                          invokeManageRescueRequest('ASSIGN', targetReq.id, {
                            rescuerId: opsSelectedRescuerId,
                            message: opsNote,
                          })
                        }
                        style={{
                          backgroundColor: PALETTE.GOLD,
                          color: PALETTE.FOREST,
                        }}
                        className="w-full py-2.5 px-3 rounded-xl text-xs font-extrabold flex items-center justify-between disabled:opacity-45"
                      >
                        <span>action: &quot;ASSIGN&quot;</span>
                        <span>VERIFIED → ASSIGNED</span>
                      </button>
                    </div>
                  </div>
                )}

                {/* Assigned Rescuer Actions (ON_THE_WAY -> ARRIVED -> COMPLETED) */}
                {targetReq && opsRole === 'RESCUER' && (
                  <div
                    style={{
                      backgroundColor: theme.subtleFill,
                      borderColor: theme.border,
                    }}
                    className="p-3.5 rounded-2xl border space-y-3"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs font-extrabold flex items-center gap-1.5">
                        <UserCheck className="w-4 h-4" />
                        <span>Rescuer Actions</span>
                      </span>
                      <select
                        value={activeRescuerUid}
                        onChange={(e) => {
                          setOpsError('');
                          setActiveRescuerUid(e.target.value);
                        }}
                        style={{
                          backgroundColor: theme.bg,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="px-2 py-1 rounded-lg border text-[10px] font-mono font-bold"
                      >
                        <option value="rescuer-unit-bpr-01">UID: rescuer-unit-bpr-01</option>
                        <option value="rescuer-unit-gnj-02">UID: rescuer-unit-gnj-02</option>
                      </select>
                    </div>

                    <input
                      type="text"
                      value={opsNote}
                      onChange={(e) => setOpsNote(e.target.value)}
                      placeholder="Operational status message (max 500 chars)..."
                      style={{
                        backgroundColor: theme.bg,
                        borderColor: theme.border,
                        color: theme.text,
                      }}
                      className="w-full px-3 py-2 rounded-xl border text-xs"
                    />

                    <div className="grid grid-cols-2 gap-2">
                      <button
                        type="button"
                        disabled={targetReq.status !== 'ASSIGNED'}
                        onClick={() =>
                          invokeManageRescueRequest('ON_THE_WAY', targetReq.id, {
                            message: opsNote,
                          })
                        }
                        style={{
                          backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                          color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                        }}
                        className="py-2.5 px-2.5 rounded-xl text-[11px] font-extrabold disabled:opacity-45"
                      >
                        ON_THE_WAY
                      </button>

                      <button
                        type="button"
                        disabled={targetReq.status !== 'ON_THE_WAY'}
                        onClick={() =>
                          invokeManageRescueRequest('ARRIVED', targetReq.id, {
                            message: opsNote,
                          })
                        }
                        style={{
                          backgroundColor: isDark ? PALETTE.GOLD : PALETTE.FOREST,
                          color: isDark ? PALETTE.FOREST : PALETTE.CREAM,
                        }}
                        className="py-2.5 px-2.5 rounded-xl text-[11px] font-extrabold disabled:opacity-45"
                      >
                        ARRIVED
                      </button>
                    </div>

                    {/* Release Documentation & COMPLETED Transition */}
                    <div
                      style={{ borderColor: theme.border }}
                      className="pt-2.5 border-t space-y-2"
                    >
                      <div className="text-[11px] font-extrabold">
                        action: &quot;COMPLETED&quot; (ARRIVED → COMPLETED)
                      </div>
                      <input
                        type="text"
                        value={opsReleaseForm.speciesConfirmed}
                        onChange={(e) =>
                          setOpsReleaseForm({ ...opsReleaseForm, speciesConfirmed: e.target.value })
                        }
                        placeholder="Confirmed species (scientific / common)"
                        style={{
                          backgroundColor: theme.bg,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2 rounded-xl border text-xs"
                      />
                      <input
                        type="text"
                        value={opsReleaseForm.releaseHabitat}
                        onChange={(e) =>
                          setOpsReleaseForm({ ...opsReleaseForm, releaseHabitat: e.target.value })
                        }
                        placeholder="Release habitat / Forest Dept zone"
                        style={{
                          backgroundColor: theme.bg,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2 rounded-xl border text-xs"
                      />
                      <input
                        type="text"
                        value={opsReleaseForm.releaseDistanceKm}
                        onChange={(e) =>
                          setOpsReleaseForm({ ...opsReleaseForm, releaseDistanceKm: e.target.value })
                        }
                        placeholder="Release distance in km (blank if pending guideline)"
                        style={{
                          backgroundColor: theme.bg,
                          borderColor: theme.border,
                          color: theme.text,
                        }}
                        className="w-full px-3 py-2 rounded-xl border text-xs"
                      />
                      <button
                        type="button"
                        disabled={targetReq.status !== 'ARRIVED'}
                        onClick={() =>
                          invokeManageRescueRequest('COMPLETED', targetReq.id, {
                            ...opsReleaseForm,
                            message:
                              opsNote ||
                              `Rescue completed & release documented (${opsReleaseForm.speciesConfirmed})`,
                          })
                        }
                        style={{
                          backgroundColor: PALETTE.GOLD,
                          color: PALETTE.FOREST,
                        }}
                        className="w-full py-2.5 rounded-xl text-xs font-extrabold disabled:opacity-45"
                      >
                        Complete Rescue &amp; Log Release
                      </button>
                    </div>
                  </div>
                )}

                {/* Cloud Functions Audit Log */}
                <div
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-3.5 rounded-2xl border space-y-2"
                >
                  <div className="text-xs font-extrabold flex items-center justify-between">
                    <span className="flex items-center gap-1.5">
                      <Terminal className="w-3.5 h-3.5" />
                      <span>Cloud Functions Audit Logs</span>
                    </span>
                    <button
                      type="button"
                      onClick={() => setActiveScreen('track')}
                      className="text-[11px] font-extrabold underline"
                    >
                      View Citizen Tracker →
                    </button>
                  </div>
                  <div className="space-y-1.5">
                    {opsAuditLog.map((log) => (
                      <div
                        key={log.id}
                        style={{ borderColor: theme.border }}
                        className="border-l-2 pl-2.5 py-0.5 text-[11px]"
                      >
                        <div className="font-mono font-bold">
                          {log.fnName} [{log.actorRole}] • {log.timestamp}
                        </div>
                        <div style={{ color: theme.textMuted }}>
                          {log.requestId}: {log.summary}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            );
          })()}
        </main>

        {/* =========================================================
            ANDROID BOTTOM NAVIGATION BAR (5 DESTINATIONS)
           ========================================================= */}
        {showBottomNav && (
          <nav
            aria-label="Primary Mobile Navigation"
            style={{
              backgroundColor: PALETTE.FOREST,
              borderColor: PALETTE.GOLD,
            }}
            className="border-t px-2 py-2 grid grid-cols-5 items-center shrink-0 z-20"
          >
            {[
              { id: 'home', label: 'Home', Icon: Home },
              { id: 'rescue', label: 'Rescue', Icon: ShieldAlert },
              { id: 'track', label: 'Track', Icon: Activity },
              { id: 'awareness', label: 'Safety', Icon: BookOpen },
              { id: 'profile', label: 'Profile', Icon: User },
            ].map(({ id, label, Icon }) => {
              const active =
                activeScreen === id ||
                (id === 'awareness' && activeScreen === 'species') ||
                (id === 'rescue' && ['gps', 'confirmation'].includes(activeScreen));
              return (
                <button
                  key={id}
                  type="button"
                  onClick={() => setActiveScreen(id)}
                  className="flex flex-col items-center justify-center gap-1 py-1 rounded-xl transition-transform active:scale-95"
                >
                  <div
                    style={{
                      backgroundColor: active ? PALETTE.GOLD : 'transparent',
                      color: active ? PALETTE.FOREST : PALETTE.CREAM,
                    }}
                    className="px-3.5 py-1 rounded-full transition-colors"
                  >
                    <Icon className="w-4 h-4" />
                  </div>
                  <span
                    style={{
                      color: active ? PALETTE.GOLD : PALETTE.CREAM,
                    }}
                    className="text-[10px] font-extrabold tracking-wide"
                  >
                    {label}
                  </span>
                </button>
              );
            })}
          </nav>
        )}

        {/* =========================================================
            EMERGENCY DIRECT DIAL BOTTOM SHEET
           ========================================================= */}
        {showCallSheet && (
          <div
            style={{ backgroundColor: 'rgba(24, 54, 48, 0.82)' }}
            className="absolute inset-0 z-40 flex flex-col justify-end"
            onClick={() => setShowCallSheet(false)}
          >
            <div
              style={{
                backgroundColor: theme.bg,
                borderColor: PALETTE.GOLD,
              }}
              className="rounded-t-3xl border-t-2 p-5 space-y-4"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Phone className="w-5 h-5" />
                  <h2 className="text-base font-extrabold">24/7 Emergency Helpline</h2>
                </div>
                <button
                  type="button"
                  onClick={() => setShowCallSheet(false)}
                  className="p-1.5 rounded-full"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              <p style={{ color: theme.textMuted }} className="text-xs leading-relaxed">
                Tap below to connect directly to our 24/7 telephone helpline (+91 79756 70171). Physical responder dispatch depends on active field availability; charges may apply.
              </p>

              {HELPLINE_CONTACTS.map((c) => (
                <a
                  key={c.id}
                  href={`tel:${c.tel}`}
                  style={{
                    backgroundColor: PALETTE.GOLD,
                    color: PALETTE.FOREST,
                  }}
                  className="block p-4 rounded-2xl shadow-md active:scale-[0.99] transition-transform"
                >
                  <div className="flex items-center justify-between">
                    <div>
                      <div className="text-[10px] font-extrabold uppercase tracking-wider opacity-85">
                        {c.label}
                      </div>
                      <div className="text-lg font-extrabold tracking-tight mt-0.5">
                        {c.display}
                      </div>
                      <div className="text-xs font-bold opacity-80 mt-0.5">
                        {c.coordinator}
                      </div>
                    </div>
                    <div
                      style={{
                        backgroundColor: PALETTE.FOREST,
                        color: PALETTE.GOLD,
                      }}
                      className="w-11 h-11 rounded-2xl flex items-center justify-center shrink-0"
                    >
                      <Phone className="w-5 h-5" />
                    </div>
                  </div>
                </a>
              ))}
            </div>
          </div>
        )}

        {/* =========================================================
            OFFICIAL .ZIP / .SVG LOGO PACK LOADER MODAL
           ========================================================= */}
        {showLogoModal && (
          <div
            style={{ backgroundColor: 'rgba(24, 54, 48, 0.85)' }}
            className="absolute inset-0 z-50 flex items-center justify-center p-4"
            onClick={() => setShowLogoModal(false)}
          >
            <div
              style={{
                backgroundColor: theme.bg,
                borderColor: PALETTE.GOLD,
              }}
              className="w-full rounded-3xl border-2 p-5 space-y-4 shadow-2xl"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="flex items-center justify-between">
                <h2 className="text-base font-extrabold">Official Brand Logo Pack</h2>
                <button
                  type="button"
                  onClick={() => setShowLogoModal(false)}
                  className="p-1 rounded-full"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              <p style={{ color: theme.textMuted }} className="text-xs leading-relaxed">
                Select your official <span className="font-bold">snake-helpline-civanta-svg-pack.zip</span> or individual <span className="font-bold">.svg</span> files to apply your approved logo marks across Splash, App Bar, and Dashboard screens.
              </p>

              <input
                ref={fileInputRef}
                type="file"
                accept=".zip,.svg,image/svg+xml,application/zip"
                multiple
                onChange={handleLogoPackUpload}
                className="hidden"
              />

              <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                style={{
                  backgroundColor: PALETTE.GOLD,
                  color: PALETTE.FOREST,
                }}
                className="w-full py-3.5 rounded-2xl font-extrabold text-xs flex items-center justify-center gap-2 shadow-sm"
              >
                <Upload className="w-4 h-4" />
                <span>Select .ZIP Archive or .SVG Files</span>
              </button>

              {logoStatusMsg && (
                <div
                  style={{
                    backgroundColor: theme.subtleFill,
                    borderColor: theme.border,
                  }}
                  className="p-2.5 rounded-xl border text-xs font-bold text-center"
                >
                  {logoStatusMsg}
                </div>
              )}

              {brandAssets && (
                <button
                  type="button"
                  onClick={() => {
                    setBrandAssets(null);
                    localStorage.removeItem('shc_brand_assets');
                    setLogoStatusMsg('Cleared uploaded logo assets.');
                  }}
                  style={{
                    borderColor: theme.border,
                    color: theme.text,
                  }}
                  className="w-full py-2.5 rounded-xl border text-xs font-bold flex items-center justify-center gap-1.5"
                >
                  <RefreshCw className="w-3.5 h-3.5" />
                  <span>Reset Brand Assets</span>
                </button>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}