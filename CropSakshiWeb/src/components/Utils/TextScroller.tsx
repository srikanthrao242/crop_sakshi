import React, { useState, useEffect, useRef } from 'react';
import { Typography } from '@mui/material';

interface TextScrollerProps {
  text: string;
  scrollSpeed?: number;
  style?: object;
}

const TextScroller: React.FC<TextScrollerProps> = ({ text, scrollSpeed = 50, style }) => {
  const [scrollPosition, setScrollPosition] = useState<number>(0);
  const textRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    // Declare and initialize textWidth and containerWidth within useEffect
    const handleScroll = () => {
      const textWidth = textRef.current?.scrollWidth || 0;
      const containerWidth = textRef.current?.offsetWidth || 0;

      if (scrollPosition >= textWidth) {
        setScrollPosition(-containerWidth);
      } else {
        setScrollPosition(scrollPosition + scrollSpeed);
      }
    };

    const intervalId = setInterval(handleScroll, 100); // Adjust interval for desired speed

    return () => clearInterval(intervalId); // Cleanup on unmount
  }, [scrollPosition, scrollSpeed]); // Ensure dependencies are correctly managed

  const getScrollStyles = {
    transform: `translateX(${scrollPosition}px)`,
    whiteSpace: 'nowrap',
    overflow: 'hidden',
  };

  return (
    <div ref={textRef} style={{ ...style, width: '100%', overflow: 'hidden' }}>
      <Typography variant="h6" style={getScrollStyles}>
        {text}
      </Typography>
    </div>
  );
};

export default TextScroller;
