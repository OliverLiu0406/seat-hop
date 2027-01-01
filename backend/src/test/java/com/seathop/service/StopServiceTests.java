package com.seathop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

import com.seathop.dto.CreateStopRequest;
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
        ModifyStopRequest req = new ModifyStopRequest("newStop", new BigDecimal(88), new BigDecimal(99));

        when(stopMapper.getStopById(9L)).thenReturn(stop);

        ArgumentCaptor<Stop> captor = ArgumentCaptor.forClass(Stop.class);
        stopService.modifyStop(9L, req);

        verify(stopMapper).updateById(captor.capture());
        Stop updatedStop = captor.getValue();

        assertEquals(9L, updatedStop.getId());
        assertEquals("newStop", updatedStop.getName());
        assertEquals(new BigDecimal(88), updatedStop.getLatitude());
        assertEquals(new BigDecimal(99), updatedStop.getLongitude());
    }

    @Test
    void modifyStop_validName_updateName() {
        Stop stop = addStop(9L, "oldStop", new BigDecimal(12), new BigDecimal(123));
        ModifyStopRequest req = new ModifyStopRequest("newStop", null, null);

        when(stopMapper.getStopById(9L)).thenReturn(stop);

        ArgumentCaptor<Stop> captor = ArgumentCaptor.forClass(Stop.class);
        stopService.modifyStop(9L, req);

        verify(stopMapper).updateById(captor.capture());
        Stop updatedStop = captor.getValue();

        assertEquals(9L, updatedStop.getId());
        assertEquals("newStop", updatedStop.getName());
        assertEquals(null, updatedStop.getLatitude());
        assertEquals(null, updatedStop.getLongitude());
    }

    @Test
    void modifyStop_newLatLonExist_throwException() {
        Stop stop = addStop(9L, "anotherStop", new BigDecimal(88), new BigDecimal(99));
        ModifyStopRequest req = new ModifyStopRequest(null, new BigDecimal(12), new BigDecimal(123));

        when(stopMapper.getStopById(9L)).thenReturn(stop);
        when(stopMapper.updateById(any(Stop.class))).thenThrow(new DuplicateKeyException("duplicate"));

        var ex = assertThrows(BusinessException.class, () -> stopService.modifyStop(9L, req));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void getAllStops_stopsExist_returnAllStops() {
        Stop stop1 = new Stop(1L, "defaultStop", new BigDecimal(11), new BigDecimal(111), null, null);
        Stop stop2 = new Stop(2L, "someWhere", new BigDecimal(21), new BigDecimal(211), null, null);

        when(stopMapper.getAllStops()).thenReturn(List.of(stop1, stop2));

        var result = stopService.getAllStops();

        assertEquals(List.of(stop1, stop2), result.stops());
    }

    @Test
    void getStopsByName_nameExist_returnStops() {
        Stop stop = new Stop(1L, "someWhere", new BigDecimal(11), new BigDecimal(111), null, null);

        when(stopMapper.getAllStopsByName("someWhere")).thenReturn(List.of(stop));

        var result = stopService.getStopsByName("someWhere");

        assertEquals(List.of(stop), result.stops());
    }

    @Test
    void getStopsByName_nameNotExist_returnEmptyList() {
        when(stopMapper.getAllStopsByName("someWhereDoesntExist")).thenReturn(List.of());

        var result = stopService.getStopsByName("someWhereDoesntExist");

        assertEquals(0, result.stops().size());
    }
}
