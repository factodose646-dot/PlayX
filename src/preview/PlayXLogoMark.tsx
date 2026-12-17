import React from 'react';

interface PlayXLogoMarkProps {
  size?: number;
  monochrome?: boolean;
  className?: string;
}

/**
 * Web SVG rendition of the PlayX kinetic play-prism mark defined in
 * app/src/main/res/drawable/ic_launcher_foreground.xml and ic_splash_logo.xml.
 */
export function PlayXLogoMark({
  size = 64,
  monochrome = false,
  className = '',
}: PlayXLogoMarkProps) {
  const frameStroke = monochrome ? '#F4F6FB' : 'url(#playxFrameGradient)';
  const prismFill = monochrome ? '#F4F6FB' : 'url(#playxPrismGradient)';
  const slashFill = monochrome ? '#08090D' : 'url(#playxSlashGradient)';

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 108 108"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      role="img"
      aria-label="PlayX kinetic prism logo"
    >
      <defs>
        <linearGradient id="playxFrameGradient" x1="26" y1="26" x2="82" y2="82" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#8B5CF6" stopOpacity="0.85" />
          <stop offset="100%" stopColor="#22D3EE" stopOpacity="0.85" />
        </linearGradient>
        <linearGradient id="playxPrismGradient" x1="40" y1="36" x2="72" y2="68" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#A855F7" />
          <stop offset="48%" stopColor="#7C3AED" />
          <stop offset="100%" stopColor="#06B6D4" />
        </linearGradient>
        <linearGradient id="playxSlashGradient" x1="35" y1="38" x2="66" y2="70" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#22D3EE" />
          <stop offset="100%" stopColor="#F4F6FB" />
        </linearGradient>
      </defs>

      <path
        d="M34 26H74L82 34V74L74 82H34L26 74V34L34 26Z"
        stroke={frameStroke}
        strokeWidth="2"
      />
      <path d="M40 34L72 54L40 74V34Z" fill={prismFill} />
      <path d="M35 38H42L66 70H59L35 38Z" fill={slashFill} />
    </svg>
  );
}
