package com.arinax.services.impl;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.arinax.config.AppConstants;
import com.arinax.entities.FullMap;
import com.arinax.entities.FullMap.FullMapStatus;
import com.arinax.entities.FullMapApproval;
import com.arinax.entities.Game;
import com.arinax.entities.GameMode;
import com.arinax.entities.Post;
import com.arinax.entities.Role;
import com.arinax.entities.TurnmentApproval;
import com.arinax.entities.User;
import com.arinax.exceptions.ApiException;
import com.arinax.exceptions.ResourceNotFoundException;
import com.arinax.playloads.FullMapDto;
import com.arinax.playloads.FullMapResponse;
import com.arinax.playloads.NotificationDto;
import com.arinax.playloads.PostDto;
import com.arinax.playloads.TurnmentApprovalDto;
import com.arinax.repositories.FullMapApprovalRepo;
import com.arinax.repositories.FullMapRepo;
import com.arinax.repositories.GameModeRepo;
import com.arinax.repositories.GameRepo;
import com.arinax.repositories.MapRepo;
import com.arinax.repositories.RoleRepo;
import com.arinax.repositories.UserRepo;
import com.arinax.services.FullMapService;
import com.arinax.services.NotificationService;
import java.util.Map;
//import com.arinax.entities.Map;
@Service
public class FullMapServiceImpl implements FullMapService{

	 @Autowired
	    private FullMapRepo fullMapRepo;

	    @Autowired
	    private ModelMapper modelMapper;

	    @Autowired
	    private UserRepo userRepo;

	    @Autowired
	    private GameRepo gameRepo;
	    
	    @Autowired
	    private GameModeRepo modeRepo;
	    
	    @Autowired
	    private RoleRepo roleRepo;
	    
	    @Autowired
	    private NotificationService notificationService;

	    
	    @Autowired
	    private FullMapApprovalRepo fullMapApprovalRepo;
	    @Autowired
	    MapRepo mapRepo;
	    
		@Override
		public FullMapDto createFullMap(FullMapDto fullMapDto, Integer userId, Integer gameId, Integer modeId,Integer mapId) {
			  User user = this.userRepo.findById(userId)
		                .orElseThrow(() -> new ResourceNotFoundException("User ", "User id", userId));

		        Game game = this.gameRepo.findById(gameId)
		                .orElseThrow(() -> new ResourceNotFoundException("Game", "game id ", gameId));
		        
		        com.arinax.entities.Map map = this.mapRepo.findById(mapId)
		        	    .orElseThrow(() -> new ResourceNotFoundException("Map", "map id ", mapId));

		        GameMode mode = this.modeRepo.findById(modeId)
		                .orElseThrow(() -> new ResourceNotFoundException("GameMode", "mode id ", modeId));
		        
		        Role adminRole = roleRepo.findById(AppConstants.ADMIN_USER)
		                .orElseThrow(() -> new ResourceNotFoundException("Role", "Role Id", AppConstants.ADMIN_USER));

		        boolean isAdmin = user.getRoles()
		        	    .stream()
		        	    .anyMatch(role -> role.getName().equals(adminRole.getName()));

		        	if (!isAdmin) {
		        	    throw new ApiException("Only admin can create Tournament");
		        	}
if(fullMapDto.getWinnerRewards()==null) {
	throw new ApiException("Need WinnerReqard e.g. \"5:1.8,10:1.2\"");
}

		       FullMap fulmap = this.modelMapper.map(fullMapDto, FullMap.class);
	
		       fulmap.setWinnerRewards(fullMapDto.getWinnerRewards());	       fulmap.setImageName1("");
		       fulmap.setImageName2("");
		        fulmap.setDuration(fullMapDto.getDuration());
		       fulmap.setAddedDate(LocalDateTime.now());
		       fulmap.setUser(user);
		       fulmap.setGame(game);
		       fulmap.setMap(map);
		       fulmap.setGameMode(mode);
		       fulmap.setContent(fullMapDto.getContent());
		       fulmap.setEntryFee(fullMapDto.getEntryFee());
		       fulmap.setMaxplayer(fullMapDto.getMaxplayer());
		       fulmap.setPricePool(fullMapDto.getPricePool());
		       fulmap.setRoomId(fullMapDto.getRoomId());
		       fulmap.setRoomPw(fullMapDto.getRoomPw());
		        
		        LocalDateTime startTime = fullMapDto.getStartTime();

		        if (startTime == null) {
		            throw new ApiException("Start time cannot be null");
		        }

		        if (startTime.isBefore(LocalDateTime.now())) {
		            throw new ApiException("Start time must be in the future");
		        }

		        	fulmap.setStartTime(startTime);  
		   
		            fulmap.setStatus(FullMap.FullMapStatus.PENDING);
		          
		        //notification to all user 
		      FullMap newmap = this.fullMapRepo.save(fulmap);  
		        
		        return this.modelMapper.map(newmap, FullMapDto.class);
		    
		}

		@Override
		public FullMapDto updateFullMap(FullMapDto fullMapDto, Integer fullmapId, Principal principal) {

		    FullMap map = this.fullMapRepo.findById(fullmapId)
		            .orElseThrow(() -> new ResourceNotFoundException("FullMap", "FullMap id", fullmapId));

		    Role adminRole = roleRepo.findById(AppConstants.ADMIN_USER)
		            .orElseThrow(() -> new ResourceNotFoundException("Role", "Role Id", AppConstants.ADMIN_USER));

//		    if (map.getStatus() == FullMap.FullMapStatus.PRIVATE) {
//		        throw new ApiException("You can't update during private status");
//		    }

		    String username = principal.getName();
		    User user = this.userRepo.findByEmail(username)
		            .orElseThrow(() -> new ResourceNotFoundException(User.class, "email", username));

		    boolean isAdmin = user.getRoles()
		            .stream()
		            .anyMatch(role -> role.getName().equals(adminRole.getName()));

		    if (!isAdmin) {
		        throw new ApiException("Only admin can Update Tournament");
		    }

		    // Initialize variables as null (so we can set later if present)
		    Game game = null;
		    GameMode mode = null;
		    com.arinax.entities.Map maptype = null;

		    if (fullMapDto.getGame() != null && fullMapDto.getGame().getGameId() != null) {
		        game = this.gameRepo.findById(fullMapDto.getGame().getGameId())
		                .orElseThrow(() -> new ResourceNotFoundException("Game", "game id", fullMapDto.getGame().getGameId()));
		        map.setGame(game);
		    }

		    if (fullMapDto.getGameMode() != null && fullMapDto.getGameMode().getModeId() != null) {
		        mode = this.modeRepo.findById(fullMapDto.getGameMode().getModeId())
		                .orElseThrow(() -> new ResourceNotFoundException("GameMode", "mode id", fullMapDto.getGameMode().getModeId()));
		        map.setGameMode(mode);
		    }

		    if (fullMapDto.getMap() != null && fullMapDto.getMap().getMapId() != null) {
		        maptype = this.mapRepo.findById(fullMapDto.getMap().getMapId())
		                .orElseThrow(() -> new ResourceNotFoundException("Map", "map id ", fullMapDto.getMap().getMapId()));
		        map.setMap(maptype);
		    }

		    if (fullMapDto.getTitle() != null) {
		        map.setTitle(fullMapDto.getTitle());
		    }
		    if (fullMapDto.getContent() != null) {
		        map.setContent(fullMapDto.getContent());
		    }
		    if (fullMapDto.getEntryFee() != null) {
		        map.setEntryFee(fullMapDto.getEntryFee());
		    }
		    if (fullMapDto.getImageName1() != null) {
		        map.setImageName1(fullMapDto.getImageName1());
		        
		    }
		    if (fullMapDto.getImageName2() != null) {
		        map.setImageName2(fullMapDto.getImageName2());
		    
		    }

		    if(fullMapDto.getRoomId()!=null) {
		    	map.setRoomId(fullMapDto.getRoomId());
		    }
		    if(fullMapDto.getRoomPw()!=null) {
		    	map.setRoomPw(fullMapDto.getRoomPw());
		    }
		    map.setStatus(FullMap.FullMapStatus.PENDING);

		    FullMap updated = this.fullMapRepo.save(map);

		    return this.modelMapper.map(updated, FullMapDto.class);
		}
		
		
		
		
		 @Override
		    public FullMapDto completeFullMap(Integer fullmapId) {
			 FullMap map = this.fullMapRepo.findById( fullmapId)
		                .orElseThrow(() -> new ResourceNotFoundException("FullMap", "FullMap id", fullmapId));

		        // Only allow approval if status is PENDING
		        if (map.getStatus() != FullMap.FullMapStatus.PENDING) { //pending hunai paro
		            throw new ApiException("FullMap Can only Complete if Active");
		        }

		        map.setStatus(FullMap.FullMapStatus.PRIVATE);
		      


		        FullMap approvedFullMap = this.fullMapRepo.save(map);
		       
		        List<FullMapApproval> pendingRequests = fullMapApprovalRepo.findByFullMap_FullMapIdAndStatusOrderByRequestAtAsc(fullmapId, FullMapApproval.ApprovedStatus.PENDING);
		        		
			    for (FullMapApproval req : pendingRequests) {
			    	//if(!req.getPostAppId().equals(pendingRequests.g))
			    	 req.setStatus(FullMapApproval.ApprovedStatus.REJECTED);
			    	 fullMapApprovalRepo.save(req);
			         
			            Map<String, String> Reject = new HashMap<>();
			            Reject.put("fullMapAppId", String.valueOf(req.getFullMapAppId()));
			            Reject.put("Status", req.getStatus().name());
			            
			            // Send rejection notification
			            NotificationDto rejectNotification = new NotificationDto();
			            rejectNotification.setMessage("Your request for the FullMap has been rejected");
			            notificationService.createNotification(rejectNotification, req.getUser().getId(), Reject);
			        }
			
		        return this.modelMapper.map(approvedFullMap, FullMapDto.class);

		}
		    
		 


		@Override
		public void deleteFullMap(Integer  fullmapId) {
			FullMap map = this.fullMapRepo.findById( fullmapId)
		                .orElseThrow(() -> new ResourceNotFoundException(" FullMap ", "FullMap id",  fullmapId));

		        this.fullMapRepo.delete(map);

		}

		@Override
		public FullMapResponse getAllFullMap(Integer pageNumber, Integer pageSize, String sortBy, String sortDir) {
			 Sort sort = (sortDir.equalsIgnoreCase("asc")) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

		        Pageable p = PageRequest.of(pageNumber, pageSize, sort);
		        
		        Page<FullMap> pageMap = this.fullMapRepo.findByStatus(FullMap.FullMapStatus.PENDING, p);


		        List<FullMap> allMaps = pageMap.getContent();

		        List<FullMapDto> mapDtos = allMaps.stream().map((map) -> this.modelMapper.map(map, FullMapDto.class))
		                .collect(Collectors.toList());

		        FullMapResponse MapResponse = new FullMapResponse();

		        MapResponse.setPageNumber(pageMap.getNumber());
		        MapResponse.setContent( mapDtos);
		        MapResponse.setPageSize(pageMap.getSize());
		       MapResponse.setTotalElements(pageMap.getTotalElements());

		        MapResponse.setTotalPages(pageMap.getTotalPages());
		        MapResponse.setLastPage(pageMap.isLast());

		        return MapResponse;
		}

		@Override
		public FullMapResponse getFullMapsByStatus(FullMapStatus status, Integer pageNumber, Integer pageSize,
				String sortBy, String sortDir) {
			 Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
		        Pageable p= PageRequest.of(pageNumber, pageSize, sort);

		        Page<FullMap> pageMap = this.fullMapRepo.findByStatus(status, p);

			       // Page<Post> pagePost = this.postRepo.findAll(p);

			        List<FullMap> allMaps = pageMap.getContent();

			        List<FullMapDto> mapDtos = allMaps.stream().map((map) -> this.modelMapper.map(map, FullMapDto.class))
			                .collect(Collectors.toList());
		        FullMapResponse MapResponse = new FullMapResponse();

		        MapResponse.setPageNumber(pageMap.getNumber());
		        MapResponse.setContent( mapDtos);
		        MapResponse.setPageSize(pageMap.getSize());
		       MapResponse.setTotalElements(pageMap.getTotalElements());

		        MapResponse.setTotalPages(pageMap.getTotalPages());
		        MapResponse.setLastPage(pageMap.isLast());

		        return MapResponse;
		}
		 @Override
		    public List<FullMapDto> getFullMapsByGameAndMode(Integer gameId, Integer modeId) {
			 Game game = this.gameRepo.findById(gameId)
		                .orElseThrow(() -> new ResourceNotFoundException("Game", "game id ", gameId));
		        
			 GameMode mode = this.modeRepo.findById(modeId)
		                .orElseThrow(() -> new ResourceNotFoundException("GameMode", "mode id ", modeId));
		        
		        List<FullMap> maps = fullMapRepo.findByGame_GameIdAndGameMode_ModeId(gameId, modeId);
		        return maps.stream()
		                .map(m -> modelMapper.map(m, FullMapDto.class))
		                .collect(Collectors.toList());
		    }
		
		@Override
		public FullMapDto getFullMapById(Integer  fullmapId) {
			FullMap fullMap = this.fullMapRepo.findById( fullmapId)
	                .orElseThrow(() -> new ResourceNotFoundException("FullMap", "FullMap id",  fullmapId));
	        return this.modelMapper.map(fullMap, FullMapDto.class);
		}

		@Override
		public List<FullMapDto> getFullMapsByUser(Integer userId) {
			 User user = this.userRepo.findById(userId)
		                .orElseThrow(() -> new ResourceNotFoundException("User ", "userId ", userId));
		        List<FullMap> maps = this.fullMapRepo.findByUser(user);

		        List<FullMapDto> mapDtos = maps.stream().map((map) -> this.modelMapper.map(map, FullMapDto.class))
		                .collect(Collectors.toList());

		        return mapDtos;
		}

		@Override
		public List<FullMapDto> searchFullMaps(String keyword) {
			 List<FullMap> maps = this.fullMapRepo.searchByTitle("%" + keyword + "%");
		        List<FullMapDto> mapDtos = maps.stream().map((map) -> this.modelMapper.map(map, FullMapDto.class)).collect(Collectors.toList());
		        return mapDtos;
		}

		@Override
		public List<FullMapDto> getFullMapsByGame(Integer gameId) {
			 Game cat = this.gameRepo.findById(gameId)
		                .orElseThrow(() -> new ResourceNotFoundException("Game", "game id", gameId));
		        List<FullMap> maps = this.fullMapRepo.findByGame(cat);

		        List<FullMapDto> mapDtos = maps.stream().map((map) -> this.modelMapper.map(map, FullMapDto.class))
		                .collect(Collectors.toList());

		        return mapDtos;
		}

		@Override
		public FullMapDto rejectFullMap(Integer  fullmapId) {
			FullMap map = this.fullMapRepo.findById( fullmapId)
	                 .orElseThrow(() -> new ResourceNotFoundException("FullMap", "FullMap id",  fullmapId));
			
	        // Only allow approval if status is PENDING
	        if (map.getStatus() != FullMap.FullMapStatus.PENDING) { //pending hunai paro
	            throw new ApiException("Turnment Can only Reject In Panding Status");
	        }

	        map.setStatus(FullMap.FullMapStatus.REJECTED);
	        FullMap approvedmap = this.fullMapRepo.save(map);
	        List<FullMapApproval> pendingRequests = fullMapApprovalRepo.findByFullMap_FullMapIdAndStatusOrderByRequestAtAsc(fullmapId, FullMapApproval.ApprovedStatus.PENDING);
    		
		    for (FullMapApproval req : pendingRequests) {
		    	//if(!req.getPostAppId().equals(pendingRequests.g))
		    	 req.setStatus(FullMapApproval.ApprovedStatus.REJECTED);
		    	 fullMapApprovalRepo.save(req);
		   
	        Map<String, String> Reject = new HashMap<>();
            Reject.put("fullMapId", String.valueOf(approvedmap.getFullMapId()));
            Reject.put("Status",approvedmap.getStatus().name());
	        NotificationDto notificationDto = new NotificationDto();
    	 notificationDto.setMessage( "Your FullMap titled '" + approvedmap.getTitle() + "' has been REJECTED By Admin.");
	        notificationService.createNotification(notificationDto, req.getUser().getId(),Reject); 
	        
		    }
	        return this.modelMapper.map(approvedmap, FullMapDto.class);
		}
		





		
}

		
		
		

		

