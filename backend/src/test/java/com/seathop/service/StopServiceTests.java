package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.seathop.dto.CreateStopRequest;
import com.seathop.dto.DeleteStopRequest;
import com.seathop.dto.ModifyStopRequest;
import com.seathop.exception.BusinessException;
import com.seathop.mapper.StopMapper;
import com.seathop.model.Stop;

@ExtendWith(MockitoExtension.class)
public class StopServiceTests {
    @Mock
    StopMapper stopMapper;
    @InjectMocks
    StopService stopService;

    private Stop addStop(Long id, String name, BigDecimal lat, BigDecimal lon) {
        Stop stop = new Stop(id, name, lat, lon, null, null);
        stopMapper.insert(stop);
        return stop;
    }

    @Test
    void createNewStop_validInfo_createSuccess() {
        BigDecimal lat = new BigDecimal("12.345678");
        BigDecimal lon = new BigDecimal("123.456789");
        CreateStopRequest req = new CreateStopRequest("testStop", lat, lon);

        when(stopMapper.isLatLonExist(lat, lon)).thenReturn(false);

        ArgumentCaptor<Stop> captor = ArgumentCaptor.forClass(Stop.class);
        stopService.createNewStop(req);

        verify(stopMapper).insert(captor.capture());
        Stop stop = captor.getValue();

        assertEquals("testStop", stop.getName());
        assertEquals(lat, stop.getLatitude());
        assertEquals(lon, stop.getLongitude());
    }

    @Test
    void createNewStop_duplicateLatLon_throwException() {
        BigDecimal lat = new BigDecimal("12.345678");
        BigDecimal lon = new BigDecimal("123.456789");
        CreateStopRequest req = new CreateStopRequest("secondStop", lat, lon);

        when(stopMapper.isLatLonExist(lat, lon)).thenReturn(true);

        assertThrows(BusinessException.class, () -> stopService.createNewStop(req));
    }

    @Test
    void modifyStop_validNameLatLon_updateNameLatLon() {
        Stop stop = addStop(9L, "oldStop", new BigDecimal(12), new BigDecimal(123));
        ModifyStopRequest req = new ModifyStopRequest(9L, "newStop", new BigDecimal(88), new BigDecimal(99));

        when(stopMapper.updateName(9L, "newStop")).thenReturn(1);
        when(stopMapper.updateLatitude(9L, new BigDecimal(88))).thenReturn(1);
        when(stopMapper.updateLongitude(9L, new BigDecimal(99))).thenReturn(1);
        when(stopMapper.findStopById(9L)).thenReturn(stop);

        stopService.modifyStop(req);

        verify(stopMapper).updateName(9L, "newStop");
        verify(stopMapper).updateLatitude(9L, new BigDecimal(88));
        verify(stopMapper).updateLongitude(9L, new BigDecimal(99));
    }

    @Test
    void modifyStop_validName_updateName() {
        Stop stop = addStop(9L, "oldStop", new BigDecimal(12), new BigDecimal(123));
        ModifyStopRequest req = new ModifyStopRequest(9L, "newStop", null, null);

        when(stopMapper.updateName(9L, "newStop")).thenReturn(1);
        when(stopMapper.findStopById(9L)).thenReturn(stop);

        stopService.modifyStop(req);

        verify(stopMapper).updateName(9L, "newStop");
        verify(stopMapper, never()).updateLatitude(any(), any());
        verify(stopMapper, never()).updateLongitude(any(), any());
    }

    @Test
    void modifyStop_newLatLonExist_throwException() {
        Stop stop = addStop(9L, "anotherStop", new BigDecimal(88), new BigDecimal(99));
        ModifyStopRequest req = new ModifyStopRequest(9L, null, new BigDecimal(12), new BigDecimal(123));

        when(stopMapper.findStopById(9L)).thenReturn(stop);
        when(stopMapper.isLatLonExist(new BigDecimal(12), new BigDecimal(123))).thenReturn(true);

        assertThrows(BusinessException.class, () -> stopService.modifyStop(req));

        verify(stopMapper, never()).updateName(9L, "newStop");
        verify(stopMapper, never()).updateLatitude(9L, new BigDecimal(88));
        verify(stopMapper, never()).updateLongitude(9L, new BigDecimal(99));
    }

    @Test
    void deleteStop_stopExist_deleteSuccess() {
        Stop stop = addStop(9L, "somewhere", new BigDecimal(88), new BigDecimal(99));
        DeleteStopRequest req = new DeleteStopRequest(9L);
        when(stopMapper.findStopById(9L)).thenReturn(stop);

        stopService.deleteStop(req);

        verify(stopMapper).deleteById(9L);
    }

    @Test
    void deleteStop_stopNotExist_throwException() {
        DeleteStopRequest req = new DeleteStopRequest(9L);
        when(stopMapper.findStopById(9L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> stopService.deleteStop(req));

        verify(stopMapper, never()).deleteById(anyLong());
    }
}
