import React, { useEffect, useState } from 'react';
import { Box, Button, Typography, useMediaQuery, useTheme } from '@mui/material';
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos';
import ArrowBackIosIcon from '@mui/icons-material/ArrowBackIos';
import { NotificationsActions } from '../../api/actions/NotificationsActions';

const CarouselWithAutoScroll: React.FC = () => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));
  const [currentSlide, setCurrentSlide] = useState(0);
  const [slides, setSlides] = useState<any>();

  const [limit, setLimit] = useState<number>(3)
  const [offset, setOffset] = useState<number>(0)

  useEffect(() => {
    NotificationsActions.GetAllEventNotifications(limit, offset, { withImage: true }).then(res => {
      if (res.payload && res.payload.length > 0) {
        setSlides(
          res.payload.map(v => ({
            id: v.id,
            title: v.displayMessage,
            content: v.reason,
            backgroundImage: v.image,
          }))
        );
      }
    });
  }, []);

  const nextSlide = () => {
    if (slides && slides.length > -1)
      setCurrentSlide(prev => (prev + 1) % slides.length);
  };

  const prevSlide = () => {
    if (slides && slides.length > -1)
      setCurrentSlide(prev => (prev === 0 ? slides.length - 1 : prev - 1));
  };

  useEffect(() => {
    const interval = setInterval(() => {
      nextSlide();
    }, 2000);

    return () => clearInterval(interval);
  }, []);

  return (
    <Box
      sx={{
        position: 'relative',
        width: '100%',
        height: '100%', // Set fixed height for the carousel
        maxWidth: 600,
        margin: 'auto',
        overflow: 'hidden',
        bgcolor: 'background.paper',
        boxShadow: 3,
        borderRadius: 2,
      }}
    >
      {/* Slide Content */}
      <Box
        sx={{
          display: 'flex',
          transform: `translateX(-${currentSlide * 100}%)`,
          transition: 'transform 0.5s ease',
          height: '100%', // Ensure slides take full height
        }}
      >
        {slides && slides.length > 0 ? slides.map((slide: { id: React.Key | null | undefined; backgroundImage: any; title: string | number | boolean | React.ReactElement<any, string | React.JSXElementConstructor<any>> | Iterable<React.ReactNode> | React.ReactPortal | null | undefined; content: string | number | boolean | React.ReactElement<any, string | React.JSXElementConstructor<any>> | Iterable<React.ReactNode> | React.ReactPortal | null | undefined; }) => (
          <Box
            key={slide.id}
            sx={{
              width: '100%',
              height: '100%', // Fill the carousel height
              flexShrink: 0,
              p: 4,
              textAlign: 'center',
              color: '#fff',
              backgroundImage: `url(${slide.backgroundImage})`,
              backgroundSize: 'cover',
              backgroundPosition: 'center',
              backgroundColor: slide.backgroundImage ? 'transparent' : 'grey.800',
            }}
          >
            <Typography variant="h5" sx={{ textShadow: '0 0 10px rgba(0,0,0,0.5)' }}>
              {slide.title}
            </Typography>
            <Typography variant="body1" sx={{ mt: 2, textShadow: '0 0 10px rgba(0,0,0,0.5)' }}>
              {slide.content}
            </Typography>
          </Box>
        )) : <></>}
      </Box>

      {/* Navigation Buttons */}
      <Button
        onClick={prevSlide}
        sx={{
          position: 'absolute',
          top: '50%',
          left: 16,
          transform: 'translateY(-50%)',
          zIndex: 1,
          color: '#fff',
          bgcolor: 'rgba(0, 0, 0, 0.5)',
          minWidth: 0,
          padding: '8px',
          borderRadius: '50%',
          '&:hover': {
            bgcolor: 'rgba(0, 0, 0, 0.7)',
          },
        }}
      >
        <ArrowBackIosIcon />
      </Button>
      <Button
        onClick={nextSlide}
        sx={{
          position: 'absolute',
          top: '50%',
          right: 16,
          transform: 'translateY(-50%)',
          zIndex: 1,
          color: '#fff',
          bgcolor: 'rgba(0, 0, 0, 0.5)',
          minWidth: 0,
          padding: '8px',
          borderRadius: '50%',
          '&:hover': {
            bgcolor: 'rgba(0, 0, 0, 0.7)',
          },
        }}
      >
        <ArrowForwardIosIcon />
      </Button>

      {/* Indicator */}
      <Box
        sx={{
          display: 'flex',
          justifyContent: 'center',
          position: 'absolute',
          bottom: 16,
          left: 0,
          right: 0,
          zIndex: 1,
        }}
      >
        {slides && slides.map((_: any, index: React.Key | null | undefined) => (
          <Box
            key={index}
            sx={{
              height: 10,
              width: 10,
              bgcolor: index === currentSlide ? 'primary.main' : 'grey.400',
              borderRadius: '50%',
              mx: 0.5,
              transition: 'background-color 0.3s ease',
            }}
          />
        ))}
      </Box>
    </Box>
  );
};

export default CarouselWithAutoScroll;
