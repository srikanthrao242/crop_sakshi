// ParentComponent.tsx

import React, { useEffect, useState } from 'react';
import AddSocietyComponent from './AddSocietyComponent';
import { ISocietyData } from '../../api/Payload';
import { SocietyActions } from '../../api/actions/SocietyActions';
import { useSociety } from '../../context/SocietyContext';
import uuid from 'react-uuid';

interface ISocietyComponent {
}

const SocietyComponent: React.FC<ISocietyComponent> = () => {

  const societyContext = useSociety()

  const [society, setSociety] = useState<ISocietyData>()

  useEffect(() => {
    if (societyContext.editSocietyContext) {
      setSociety(societyContext.editSocietyContext)
    }
  }, [societyContext.editSocietyContext])

  const handleSubmit = (formData: ISocietyData) => {
    if (societyContext?.editSocietyContext?.id) {
      //formData.id = societyContext.editSocietyContext.id
      //SocietyActions.UpdateSocietyData(formData);        
    } else {
      formData.id = uuid()
      SocietyActions.AddSocietyData(formData).then(() => {
        SocietyActions.GetSocietyListFilter({}, 1000, 0).then(results => {
          if (results !== null && !("error" in results))
            if (results?.payload)
              societyContext.setSocieties(results.payload)
        })
      })
    }
  };

  return (
    <div>
      <AddSocietyComponent initialData={society} onSubmit={handleSubmit} />
    </div>
  );
};

export default SocietyComponent;
