(function () {
	var myModule = angular.module('myApp', ['ngAnimate','ngTouch','ui.bootstrap','ui.grid','ui.grid.selection', 'ui.grid.exporter', 'ui.grid.resizeColumns', 'ui.grid.pagination', 'ngRoute', 'AxelSoft','tree.dropdown', 'angular-loading-bar', 'pascalprecht.translate']);

	myModule.config(function ($routeProvider) {
		$routeProvider
		.when('/SYSTEM', {
			templateUrl : "system.htm",
			controller : 'MainCtrl'
		})
		.when('/FUNCTION', {
			templateUrl : "function.htm",
			controller : 'MainCtrl'
		})
		.when('/COMPONENT', {
			templateUrl : "component.htm",
			controller : 'MainCtrl'
		})
		.when('/ACTIVECHAIN', {
			templateUrl : "activechain.htm",
			controller : 'MainCtrl'
		})
		.when('/PARTNUMBER', {
			templateUrl : "partNumber.htm",
			controller : 'MainCtrl'
		})
		
		.otherwise({
			redirectTo : '/'
		});
	});
	//Configue to http provider.
	myModule.config(['$httpProvider', function ($httpProvider) {
		    $httpProvider.defaults.useXDomain = true;
	        delete $httpProvider.defaults.headers.common['X-Requested-With'];
    }]);
    
	myModule.config(function ($translateProvider) {
  $translateProvider.translations('en', {
    
    BUTTON_LANG_EN: 'English',
    BUTTON_LANG_DE: 'German',
	LABEL_NODETYPE:'Navigation',
	LABEL_Architecture:'Architecture',
	LABEL_Product:'Product',
	LABEL_Product_Variant:'Product Variant',
	LABEL_Product_Representation:'Product Configuration',
	LABEL_System:'System',
  LABEL_Subsystem:'Subsystem',
  LABEL_Function:'Function',
  LABEL_Subfunction:'Subfunction',
  LABEL_Main_Module:'Main Module',
  LABEL_Module:'Module',
  LABEL_Sub_Module:'Sub Module',
  LABEL_Component:'Component',
  LABEL_Active_Structure:'Active Structure',
  LABEL_Active_Chain:'Active Chain',
  LABEL_Variable:'Variable',
  LABEL_Name:'Name',
  LABEL_Link:'Link',
  LABEL_Unit:'Unit',
  LABEL_Product_Configuration:'Product Configuration',
  LABEL_Current_Value:'Current Value',
  LABEL_Fixed_Target_Value:'Fixed Target Value',
  LABEL_Low_Limit:'Low Limit',
  LABEL_Up_Limit:'Up Limit',
  LABEL_Pattern:'Pattern',
  LABEL_PAACS_PARAMETER_SERVICE:'PAACS PARAMETER SERVICE',
  LABEL_RESET:'RESET',
  LABEL_SUBMIT:'SUBMIT',
  LABEL_DOWNLOAD:'DOWNLOAD',
  OSLC_LABEL_LINKREF:'Link References',
  OSLC_LABEL_RESET:'RESET',
  LABEL_CompositeKey:'Composite Key',
	
  });
  $translateProvider.translations('de', {
    
    BUTTON_LANG_EN: 'Englisch',
    BUTTON_LANG_DE: 'Deutsch',
	LABEL_NODETYPE:'Navigation',
	LABEL_Architecture:'Architektur',
	LABEL_Product:'Baureihe',
	LABEL_Product_Variant:'Baureihen-Variante',
	LABEL_Product_Representation:'Produktkonfiguration',
	LABEL_System:'System',
   LABEL_Subsystem:'Subsystem',
  LABEL_Function:'Funktion',
  LABEL_Subfunction:'Subfunktion',
  LABEL_Main_Module:'Hauptmodul',
  LABEL_Module:'Modul',
  LABEL_Sub_Module:'Submodul',
  LABEL_Component:'Komponente',
  LABEL_Active_Structure:'Wirkgefüge',
  LABEL_Active_Chain:'Wirkkette',
  LABEL_Variable:'Variable',
  LABEL_Name:'Name',
  LABEL_Link:'Verknüpfung',
  LABEL_Unit:'Einheit',
  LABEL_Product_Configuration:'Produktkonfiguration',
  LABEL_Current_Value:'Aktueller Wert',
  LABEL_Fixed_Target_Value:'Fester Soll-Wert',
  LABEL_Low_Limit:'Unterer Grenzwert',
  LABEL_Up_Limit:'Oberer Grenzwert',
  LABEL_Pattern:'Muster',
  LABEL_PAACS_PARAMETER_SERVICE:'PAACS PARAMETER SERVICE',
  LABEL_RESET:'RESET',
  LABEL_SUBMIT:'EINREICHEN',
  LABEL_DOWNLOAD:'HERUNTERLADEN',
  OSLC_LABEL_LINKREF:'Link References',
  OSLC_LABEL_RESET:'RESET',
  LABEL_CompositeKey:'Composite Key',
	
  });
  $translateProvider.preferredLanguage('en');
});



	myModule.factory('AngelloHelper', function () {
		var buildIndex = function (source, property) {
			var tempArray = [];

			for (var i = 0, len = source.length; i < len; ++i) {
				tempArray[source[i][property]] = source[i];
			}

			return tempArray;
		};

		return {
			buildIndex : buildIndex
		};
	});

	myModule.service('AngelloModel', function ($http, $q) {
		var prodrepUrl = "restservice/parameterservice/architectures";
		var prodUrl = "restservice/parameterservice/products?archId=";
		var prodVarUrl = "restservice/parameterservice/productvariants?prodId=";
		var prodConfUrl = "restservice/parameterservice/prodvar/productconfigs?prodVarId=";
		var prodConfAllUrl = "restservice/parameterservice/productconfigs";
		var parametersByNtypePconf = "restservice/parameterservice/prodvar/nodetype/parameters?";

		var systemUrl = "restservice/parameterservice/systems";
		var subSystemUrl = "restservice/parameterservice/system/subsystems?hierarchyId=";

		var functionUrl = "restservice/parameterservice/functions";
		var subFunctionUrl = "restservice/parameterservice/function/subfunctions?functionId=";

		var activestructureUrl = "restservice/parameterservice/activestructures";
		var activeChainUrl = "restservice/parameterservice/activestructure/activechains?activestructureId=";

		var mainModuleUrl = "restservice/parameterservice/mainmodules";
		var moduleUrl = "restservice/parameterservice/mainmodule/submodules?moduleId=";
		var subModuleUrl = "restservice/parameterservice/submodule/components?submoduleId=";
		var componentUrl = "restservice/parameterservice/component/compvariants?componentId=";
		

		var prodConfAllWithNoParentUrl="restservice/parameterservice/prodconfigs";
		var componentAllWithNoParentUrl="restservice/parameterservice/compvariants";
		var partNumberAllUrl="restservice/parameterservice/partnumbers";

		var nodeTypes = [{
				name : 'ARCHITECTURE',
				dname : 'PRODUCT CONFIGURATION'
			}, {
				name : 'SYSTEM',
				dname : 'SYSTEM'
			}, {
				name : 'FUNCTION',
				dname : 'FUNCTION'
			}, {
				name : 'COMPONENT',
				dname : 'COMPONENT'
			}, {
				name : 'ACTIVECHAIN',
				dname : 'ACTIVE CHAIN'
			}
		];
		
		

		var service = this;

		service.getMainModule = function () {
			return $http.put(mainModuleUrl).then(function (data) {
				return data;
			});
		};
	

		service.getModule = function (mainModuleId) {
			var temp = moduleUrl + mainModuleId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getSubModule = function (moduleId) {
			var temp = subModuleUrl + moduleId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getComponent = function (subModuleId) {
			var temp = componentUrl + subModuleId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getSystem = function () {
			return $http.put(systemUrl).then(function (data) {
				return data;
			});
		};

		service.getSubSystem = function (hierarchyId) {
			var temp = subSystemUrl + hierarchyId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getFunction = function () {
			return $http.put(functionUrl).then(function (data) {
				return data;
			});
		};

		service.getSubFunction = function (functionId) {
			var temp = subFunctionUrl + functionId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getActiveStructure = function () {
			return $http.put(activestructureUrl).then(function (data) {
				return data;
			});
		};

		service.getActiveChain = function (activeStructureId) {
			var temp = activeChainUrl + activeStructureId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getProdRep = function () {
			return $http.put(prodrepUrl).then(function (data) {
				return data;
			});
		};

		service.getProduct = function (archId) {
			var temp = prodUrl + archId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getProdVariant = function (prodId) {
			var temp = prodVarUrl + prodId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getProdConf = function (prodVarId) {
			var temp = prodConfUrl + prodVarId;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

		service.getProdConfAll = function () {
			return $http.put(prodConfAllUrl).then(function (data) {
				return data;
			});
		};

		service.getNodeTypes = function () {
			return nodeTypes;
		};
		
		service.prodConfAllWithNoParent = function () {
			return $http.put(prodConfAllWithNoParentUrl).then(function (data) {
				return data;
			});
		};
		
		//added 
		service.componentAllWithNoParent = function () {
			var temp = componentAllWithNoParentUrl;
			return $http.put(componentAllWithNoParentUrl).then(function (data) {
				return data;
			});
		};
		
		service.partNumberAll = function () {
			var temp = partNumberAllUrl;
			return $http.put(partNumberAllUrl).then(function (data) {
				return data;
			});
		};
		

		service.getParametersByNtypePconf = function (nodeType, prodConfId) {
			var nodeType = "nodeType=" + nodeType + "&&prodConfId=" + prodConfId;
			var temp = parametersByNtypePconf + nodeType;
			return $http.put(temp).then(function (data) {
				return data;
			});
		};

	});
	

	myModule.controller('MainCtrl', function (AngelloModel, AngelloHelper, $scope, $http, $location, $routeParams, $filter, $translate) {
		var main = this;
		
		$scope.gridOptions1 = {
         paginationPageSizes: [10, 25, 50, 75,100],
         paginationPageSize: 25,
		 enableFiltering: true,
		 enableColumnResizing: true,
          columnDefs: [ 
	    { displayName: 'LABEL_Variable', field: 'variable', headerCellFilter: 'translate' },
        { displayName: 'LABEL_Name', field: 'name', headerCellFilter: 'translate' },
        { displayName: 'LABEL_Link', field: 'link', headerCellFilter: 'translate' },
		{ displayName: 'LABEL_Unit', field: 'unit', headerCellFilter: 'translate' },
        { displayName: 'LABEL_Product_Configuration', field: 'prodRepName', headerCellFilter: 'translate' },
        { displayName: 'LABEL_Current_Value', field: 'currentVal', headerCellFilter: 'translate' },
		{ displayName: 'LABEL_Fixed_Target_Value', field: 'fixedVal', headerCellFilter: 'translate' },
		{ displayName: 'LABEL_Low_Limit', field: 'lowLimit', headerCellFilter: 'translate' },
        { displayName: 'LABEL_Up_Limit', field: 'upLimit', headerCellFilter: 'translate' },
        { displayName: 'LABEL_Pattern', field: 'pattern', headerCellFilter: 'translate' },
        { displayName: 'LABEL_CompositeKey', field: 'compKey', headerCellFilter: 'translate',visible: false },
		
      
    ],
    enableGridMenu: true,
    enableSelectAll: true,
	 
    exporterPdfDefaultStyle: {fontSize: 8},
    exporterPdfTableStyle: {margin: [30, 30, 30, 30]},
    exporterPdfTableHeaderStyle: {fontSize: 10, bold: true, color: 'red',width:300},
	exporterPdfFilename: 'paacsParameterResults.pdf',
    exporterPdfHeader: { text: "PAACS Parameter Results"+"-Date:"+(new Date().toISOString().slice(0,10)), style: 'headerStyle' }, 
    exporterPdfFooter: function ( currentPage, pageCount ) {
      return { text: currentPage.toString() + ' of ' + pageCount.toString(), style: 'footerStyle' };
    },
    exporterPdfCustomFormatter: function ( docDefinition ) {
      docDefinition.styles.headerStyle = { fontSize: 22, bold: true };
      docDefinition.styles.footerStyle = { fontSize: 10, bold: true };
      return docDefinition;
    },
    exporterPdfOrientation: 'landscape',
    exporterPdfPageSize: 'LETTER',
    exporterPdfMaxGridWidth: 600,
	exporterCsvFilename: 'paacsParameterResults.csv',
    exporterCsvLinkElement: angular.element(document.querySelectorAll(".custom-csv-link-location")),
	
    exporterExcelFilename: 'paacsParameterResults.xlsx',
	
	exporterExcelSheetName: 'paacsParameterResults',
    exporterExcelCustomFormatters: function ( grid, workbook, docDefinition ) {

      var stylesheet = workbook.getStyleSheet();
      var stdStyle = stylesheet.createFontStyle({
        size: 9, fontName: 'Calibri'
      });
      var boldStyle = stylesheet.createFontStyle({
        size: 9, fontName: 'Calibri', bold: true
      });
      var aFormatDefn = {
        "font": boldStyle.id,
        "alignment": { "wrapText": true }
      };
      var formatter = stylesheet.createFormat(aFormatDefn);
      // save the formatter
     // $scope.formatters['bold'] = formatter;
      var dateFormatter = stylesheet.createSimpleFormatter('date');
     // $scope.formatters['date'] = dateFormatter;

      aFormatDefn = {
        "font": stdStyle.id,
        "fill": { "type": "pattern", "patternType": "solid", "fgColor": "FFFFC7CE" },
        "alignment": { "wrapText": true }
      };
      var singleDefn = {
        font: stdStyle.id,
        format: '#,##0.0'
      };
      formatter = stylesheet.createFormat(aFormatDefn);
      // save the formatter
     // $scope.formatters['red'] = formatter;

     // Object.assign(docDefinition.styles , $scope.formatters);

      return docDefinition;
    },
    exporterExcelHeader: function (grid, workbook, sheet, docDefinition) {
        // this can be defined outside this method
        var stylesheet = workbook.getStyleSheet();
        var aFormatDefn = {
          "font": { "size": 11, "fontName": "Calibri", "bold": true },
          "alignment": { "wrapText": true }
        };
        var formatterId = stylesheet.createFormat(aFormatDefn);

        // excel cells start with A1 which is upper left corner
        sheet.mergeCells('B1', 'C1');
        var cols = [];
        // push empty data
        cols.push({ value: '' });
        // push data in B1 cell with metadata formatter
        cols.push({ value: 'PAACS PARAMETER Results'+"-Date:"+(new Date().toISOString().slice(0,10)), metadata: {style: formatterId.id} });
        sheet.data.push(cols);
    },
    exporterFieldFormatCallback: function(grid, row, gridCol, cellValue) {
     // set metadata on export data to set format id. See exportExcelHeader config above for example of creating
     // a formatter and obtaining the id
     var formatterId = null;
     if (gridCol.field === 'name' && cellValue && cellValue.startsWith('W')) {
      // formatterId = $scope.formatters['red'].id;
     }

     if (gridCol.field === 'updatedDate') {
      // formatterId = $scope.formatters['date'].id;
     }

     if (formatterId) {
       return {metadata: {style: formatterId}};
     } else {
       return null;
     }
    },
    exporterColumnScaleFactor: 4.5,
    exporterFieldApplyFilters: true,
    
    
	
    onRegisterApi: function(gridApi){
      $scope.gridApi = gridApi;
    }
  };
  
  main.setGridData = function (response) {
		main.current.component = component;
		 $scope.gridOptions1.data = response.data;
		 
	};

	    main.subfunction = [];
		main.actchain = [];
		main.subsystem = [];
	
		main.current = {};
		main.nodetypes = AngelloModel.getNodeTypes();
		//main.partNumbers=AngelloModel.partNumberAll();
		
		//main.currentNodeType = main.nodetypes[0];
		main.prodconfname = '';
		$scope.reverse = true;
		
		$scope.changeLanguage = function (key) {
           $translate.use(key);
             };
   
		main.setCurrNodeType3 = function (nodeTypeNode) {
			main.currentNodeType = nodeTypeNode;
			$location.path('/' + nodeTypeNode.name);
			//here have to add the new code...default prodconfig with no parent
			AngelloModel.prodConfAllWithNoParent().then(function (response) {
				$scope.main.prodconf = response.data;
			});
			
			//clearing part number selection
			//main.current.partNumber={};
			//main.currentPartNumber = {};
		};

		if ($location.path() == '/SYSTEM') {
			AngelloModel.getSystem().then(function (response) {
				$scope.main.system = response.data;
			});
		}
		
		if ($location.path() == '/PARTNUMBER') {
			AngelloModel.partNumberAll().then(function (response) {
				$scope.main.partNumbers = response.data;
			});
		}

		if ($location.path() == '/FUNCTION') {
			AngelloModel.getFunction().then(function (response) {
				$scope.main.function  = response.data;
		});
	}

	if ($location.path() == '/ACTIVECHAIN') {
		AngelloModel.getActiveStructure().then(function (response) {
			$scope.main.activestruct = response.data;
		});
		
		
	}
	
    if ($location.path() !=undefined) {
        AngelloModel.partNumberAll().then(function (response) {
            $scope.main.partNumbers = response.data;
        });
    }


	if ($location.path() == '/COMPONENT') {
		AngelloModel.getMainModule().then(function (response) {
			$scope.main.mainmodule = response.data;
		});
		
		//here have to add the new code...default comp with no parent
		AngelloModel.componentAllWithNoParent().then(function (response) {
			$scope.main.component = response.data;
		});
	}

	main.setCurrMainModule = function (mainModule) {
		AngelloModel.getModule(mainModule.id).then(function (response) {
			main.module = response.data;
			main.current.mainmodule = mainModule;
		});
	};

	main.setCurrModule = function (module) {
		AngelloModel.getSubModule(module.id).then(function (response) {
			main.submodule = response.data;
			main.current.module = module;
		});
	};

	main.setCurrSubModule = function (subModule) {
		AngelloModel.getComponent(subModule.id).then(function (response) {
			main.component = response.data;
			main.current.submodule = subModule;
		});
	};

	main.setCurrComponent = function (component) {
		main.current.component = component;
	};

	main.setCurrActStruct = function (activestructure) {
		main.current.activestruct = activestructure;
		AngelloModel.getActiveChain(activestructure.id).then(function (response) {
			main.actchain = response.data.nodeChilds;
			//alert("SubActChain:"+JSON.stringify(main.actchain));
			// if(Object.keys(response.data).length > 0) {
			   // // Set default selected...
               // main.actchain.selected = main.actchain[0];
			// }
			
		});
	};

	main.setCurrActChain = function (activeChain) {
		main.current.activechain = activeChain;
	};

	main.setCurrSystem = function (system) {
		main.current.system = system;
		
		AngelloModel.getSubSystem(system.hierarchyId).then(function (response) {
			main.subsystem = response.data.nodeChilds;;
			// alert("SubSystem:"+JSON.stringify(main.subsystem));
			// if(Object.keys(response.data).length > 0) {
			   // // Set default selected...
               // main.subsystem.selected = main.subsystem[0];
			// }
			
		});
	};

	main.setCurrSubSystem = function (subSystem) {
		main.current.subsystem = subSystem;
	};

	main.setCurrPartNumber = function (partNumber) {
		main.current.partNumber = partNumber;
	};

	main.setCurrFunction = function (funct) {
		main.current.function  = funct;
		AngelloModel.getSubFunction(funct.id).then(function (response) {
		    main.subfunction = response.data.nodeChilds;
		    // if(Object.keys(response.data).length > 0) {
			   // // Set default selected...
               // main.subfunction.selected = main.subfunction[0];
			// }
			
			
	});
};

main.setCurrSubFunction = function (subFunction) {
	main.current.subfunction = subFunction;
};

AngelloModel.getProdRep().then(function (response) {
	main.prodrep = response.data;
	main.prodrepIndex = AngelloHelper.buildIndex(main.prodrep, 'name');
});

main.setCurrProdRep = function (prodrep) {
	main.current.prodrep = prodrep;
	main.current.archtype = "ARCHITECTURE";
	main.current.archid = prodrep.id;
	AngelloModel.getProduct(prodrep.id).then(function (response) {
		main.product = response.data;
		main.productIndex = AngelloHelper.buildIndex(main.product, 'name');
	});
};

main.setCurrProd = function (product) {
	main.current.product = product;
	main.current.archtype = "PRODUCT";
	main.current.archid = product.id;
	AngelloModel.getProdVariant(product.id).then(function (response) {
		main.prodvariant = response.data;
		main.prodvariantIndex = AngelloHelper.buildIndex(main.prodvariant, 'name');
		
	});

};

main.setCurrProdVar = function (prodvariant) {
	if (typeof main.current !== 'undefined') {
		main.current.prodvariant = prodvariant;
		main.current.archtype = "PRODUCTVARIANT";
		main.current.archid = prodvariant.id;
	}
	AngelloModel.getProdConf(prodvariant.id).then(function (response) {
		main.prodconf = response.data;
		main.prodconfIndex = AngelloHelper.buildIndex(main.prodconf, 'name');
	});
};

main.setCurrProdConf = function (prodconf) {
	if (typeof main.current !== 'undefined') {
		main.current.prodconf = prodconf;
		main.current.archtype = "PRODUCTCONFIG";
		main.current.archid = prodconf.id;
		main.prodconfname = prodconf.name;
	}
};



$scope.parameterSubmit = function () {

	

	var onError = function (data, status, headers, config) {
		alert('Error occured.');
	}

	//alert("parameter *submit***" + JSON.stringify(main.current));
	//alert("nodeTypeName:"+main.currentNodeType.name);
	var httpUrl = '';
	//setting default
	main.hierarchyId='0';
	
	//checking for part number submit
	if (main.current.partNumber!=undefined && (($location.path() == '/' &&  main.current.partNumber.id!='0') || (main.current.partNumber.id!=undefined && main.current.partNumber.id!='0')))
	{
		httpUrl = 'restservice/parameterservice/partnumber?partNumber=' + main.current.partNumber.name;	
		
	}
	
   else if ($location.path() == '/SYSTEM' && main.currentNodeType!=undefined) {
		if (main.subsystem.selected && main.subsystem.selected.nodeId!='0') {
			main.nodeId = main.subsystem.selected.nodeId;
			main.link = main.subsystem.selected.nodeName;
			main.hierarchyId=main.subsystem.selected.hierarchyId;
			//alert("selected sub system is:"+main.nodeId + ": "+ main.link);
		} else {
			if (main.current.system.id!='0')
			{
			main.nodeId = main.current.system.id;
			main.link = main.current.system.name;
			main.hierarchyId=main.current.system.hierarchyId;
			}
			else
			{
				main.nodeId ='0';
				main.link = '';
				main.hierarchyId='0';
			}
		}
		
		main.nodeType = 'SYSTEM';
		
		if (typeof main.current.prodconf !== 'undefined' && main.current.prodconf.id!='0') {
			main.prodConfId = main.current.prodconf.id;
			main.archType = 'PRODUCTCONFIG';
		} else if (typeof main.current.prodvariant !== 'undefined' && main.current.prodvariant.id!='0') {
			main.prodConfId = main.current.prodvariant.id;
			main.archType = 'PRODUCTVARIANT';
			
		} else if (typeof main.current.product !== 'undefined' && main.current.product.id!='0') {
			main.prodConfId = main.current.product.id;
			main.archType = 'PRODUCT';
			

		} else {
			if(typeof main.current.prodrep !== 'undefined' && main.current.prodrep.id!='0'){
			main.prodConfId = main.current.prodrep.id;
			main.archType = 'ARCHITECTURE';
			
			}
			else 
				{
				main.prodConfId ='0';
				main.archType = '0';
			
				}
				
		}
		
	}

   else if ($location.path() == '/FUNCTION' && main.currentNodeType!=undefined) {
		if (main.subfunction.selected && main.subfunction.selected.nodeId!='0') {
			main.nodeId = main.subfunction.selected.nodeId;
			main.link = main.subfunction.selected.nodeName;
			// alert("selected sub function is:"+main.nodeId + ": "+ main.link);
		} else {
			 if(main.current.function.id!='0')
			    {
				 	main.nodeId = main.current.function.id;
				 	main.link = main.current.function.name;
			// alert("sub function null");
			     }
			  else
				{
					main.nodeId ='0';
					main.link = '';
				}
			 
				}
	
		main.nodeType = 'FUNCTION';
		if (typeof main.current.prodconf !== 'undefined' && main.current.prodconf.id!='0') {
			main.prodConfId = main.current.prodconf.id;
			main.archType = 'PRODUCTCONFIG';
		} else if (typeof main.current.prodvariant !== 'undefined' && main.current.prodvariant.id!='0') {
			main.prodConfId = main.current.prodvariant.id;
			main.archType = 'PRODUCTVARIANT';
			
		} else if (typeof main.current.product !== 'undefined' && main.current.product.id!='0') {
			main.prodConfId = main.current.product.id;
			main.archType = 'PRODUCT';
			

		} else {
			if(typeof main.current.prodrep !== 'undefined' &&  main.current.prodrep.id!='0'){
			main.prodConfId = main.current.prodrep.id;
			main.archType = 'ARCHITECTURE';
			
			}
			else 
				{
				main.prodConfId ='0';
				main.archType = '0';
			
				}
				
		}
	    }

   else if ($location.path() == '/ACTIVECHAIN' && main.currentNodeType!=undefined) {
	    //alert(Object.keys(main.actchain.selected).length) ;
		if (main.actchain.selected && main.actchain.selected.nodeId!='0') {
		      main.nodeId = main.actchain.selected.nodeId;
			  main.link = main.actchain.selected.nodeName;
			  //alert("selected active chain is:"+main.nodeId + ": "+ main.link);
		} else {
			if(main.current.activestruct.id!='0'){
			main.nodeId = main.current.activestruct.id;
			main.link = main.current.activestruct.name;
			}
			else
			{
				main.nodeId ='0';
				main.link = '';
			}
		}
		
		main.nodeType = 'ACTIVECHAIN';
		//product representation multi selection handling 
		if (typeof main.current.prodconf !== 'undefined' && main.current.prodconf.id!='0') {
			main.prodConfId = main.current.prodconf.id;
			main.archType = 'PRODUCTCONFIG';
		} else if (typeof main.current.prodvariant !== 'undefined' && main.current.prodvariant.id!='0') {
			main.prodConfId = main.current.prodvariant.id;
			main.archType = 'PRODUCTVARIANT';
			
		} else if (typeof main.current.product !== 'undefined' && main.current.product.id!='0') {
			main.prodConfId = main.current.product.id;
			main.archType = 'PRODUCT';
			

		} else {
			if(typeof main.current.prodrep !== 'undefined' && main.current.prodrep.id!='0'){
			main.prodConfId = main.current.prodrep.id;
			main.archType = 'ARCHITECTURE';
			
			}
			else 
				{
				main.prodConfId ='0';
				main.archType = '0';
			
				}
				
		}
	}

   else if ($location.path() == '/COMPONENT' && main.currentNodeType!=undefined) {
		if (typeof main.current.component !== 'undefined' && main.current.component.id!='0') {
			main.nodeId = main.current.component.id;
			main.link = main.current.component.name;
			main.nodeType = 'COMPONENT';
		} else if (typeof main.current.submodule !== 'undefined' && main.current.submodule.id!='0') {
			main.nodeId = main.current.submodule.id;
			main.link = main.current.submodule.name;
			main.nodeType = 'SUBMODULE';
		} else if (typeof main.current.module !== 'undefined' && main.current.module.id!='0') {
			main.nodeId = main.current.module.id;
			main.link = main.current.module.name;
			main.nodeType = 'MODULE';
		} else {
			if(main.current.mainmodule.id!='0'){
			main.nodeId = main.current.mainmodule.id;
			main.link = main.current.mainmodule.name;
			main.nodeType = 'MAINMODULE';
			}
			else
			{
				main.nodeId ='0';
				main.link = '';
			}
		}
		//product representation multi selection handling 
		if (typeof main.current.prodconf !== 'undefined' && main.current.prodconf.id!='0') {
			main.prodConfId = main.current.prodconf.id;
			main.archType = 'PRODUCTCONFIG';
		} else if (typeof main.current.prodvariant !== 'undefined' && main.current.prodvariant.id!='0') {
			main.prodConfId = main.current.prodvariant.id;
			main.archType = 'PRODUCTVARIANT';
			
		} else if (typeof main.current.product !== 'undefined' && main.current.product.id!='0') {
			main.prodConfId = main.current.product.id;
			main.archType = 'PRODUCT';
			

		} else {
			if(typeof main.current.prodrep !== 'undefined' && main.current.prodrep.id!='0'){
			main.prodConfId = main.current.prodrep.id;
			main.archType = 'ARCHITECTURE';
			
			}
			else 
				{
				main.prodConfId ='0';
				main.archType = '0';
			
				}
				
		}
	}

	

	else if(main.currentNodeType!=undefined && main.currentNodeType.name == 'ARCHITECTURE') {

		if (typeof main.current.prodconf !== 'undefined' && main.current.prodconf.id!='0') {
			main.nodeId = main.current.prodconf.id;
			main.link = '';
			main.nodeType = 'PRODUCTCONFIG';
			main.prodconfname = main.current.prodconf.name;
		} else if (typeof main.current.prodvariant !== 'undefined' && main.current.prodvariant.id!='0') {
			main.nodeId = main.current.prodvariant.id;
			main.link = '';
			main.nodeType = 'PRODUCTVARIANT';
			main.prodconfname = '';
		} else if (typeof main.current.product !== 'undefined' && main.current.product.id!='0') {
			main.nodeId = main.current.product.id;
			main.link = '';
			main.nodeType = 'PRODUCT';
			main.prodconfname = '';

		} else {
			if(typeof main.current.prodrep !== 'undefined' && main.current.prodrep.id!='0'){
			main.nodeId = main.current.prodrep.id;
			main.link = '';
			main.nodeType = 'ARCHITECTURE';
			main.prodconfname = '';
			}
			else 
				{
				main.nodeId ='0';
				main.link = '';
				main.nodeType = 'ARCHITECTURE';
				main.prodconfname = '';
				}
		}
		httpUrl = 'restservice/parameterservice/paramresults?nodeId=' + main.nodeId + '&prodConfId=0' + '&prodConfName=' + main.prodconfname + '&link=0&nodeType=' + main.nodeType + '';

	} 
	
	else {
		httpUrl = 'restservice/parameterservice/paramresults?nodeId=' + main.nodeId + '&prodConfId=' + main.prodConfId + '&prodConfName=' + main.prodconfname + '&link=' + main.link + '&nodeType=' + main.nodeType + '&archType=' + main.archType + '&hierarchyId=' + main.hierarchyId;
	}
	
	//checking for part number submit
	if ((main.currentNodeType!=undefined && !(main.currentNodeType.name == 'ARCHITECTURE')) && (main.current.partNumber==undefined || main.current.partNumber.id =='0'))
	{
		httpUrl = 'restservice/parameterservice/paramresults?nodeId=' + main.nodeId + '&prodConfId=' + main.prodConfId + '&prodConfName=' + main.prodconfname + '&link=' + main.link + '&nodeType=' + main.nodeType + '&archType=' + main.archType+ '&hierarchyId=' + main.hierarchyId;
		
	}

	
$http({
  method: 'PUT',
  url: httpUrl
}).then(function successCallback(response) {
	
	$scope.gridOptions1.data=response.data;
	
  // whatever scope attribute your binding to gridOptions
  //$scope.gridApi.core.refresh();

    // this callback will be called asynchronously
      main.resultlist = response;
		$scope.filteredList = response;
		//$scope.gridOptions1.data.push(response);
  }, function errorCallback(response) {
    // called asynchronously if an error occurs
    // or server returns response with an error status.
  });
	
	

};



$scope.search = function () {
	main.resultlist = _.filter($scope.filteredList,
			function (item) {
			return searchUtil(item, $scope.searchText);
		});

	if ($scope.searchText == '') {
		main.resultlist = $scope.filteredList;
	}
};

//***********LinkReferences Button to call the JAZZ service********************************************

$scope.linkReferences = function () {
	var data = []
	data=$scope.gridApi.selection.getSelectedRows();
	 var oslcResponse = 'oslc-response:{ "oslc:results": ['
	if(data.length>0)
		{
		 for (var i=0; i < data.length; i++) {
			 oslcResponse +=  '{"oslc:label": "' + data[i].name + '", "rdf:resource": "' + data[i].compKey + '"}, '
		     
		    }
		  oslcResponse = oslcResponse.substr(0, oslcResponse.length-2) + ']}'
	      sendResponse(oslcResponse);
		}
};
//***********LinkReferences Button to call the JAZZ service Ended********************************************

//6. create resetForm() function. This will be called on Reset button click.
$scope.resetForm = function () {

	//alert('Reset Form Submitted.');
	
		
	//Module Reset - first model then collection
	main.currMainModule = {};
	main.currModule = {};
	main.currSubModule = {};
	main.currComponent = {};

	main.mainmodule = {};
	main.module = {};
	main.submodule = {};
	main.component = {};

	//Architect reset - first model then collection
	main.currProdRep = {};
	main.currProd = {};
	main.currentProdVar = {};
	main.currProdConf = {};

	main.prodrep = {};
	main.product = {};
	main.prodvariant = {};
	main.prodconf = {};

	//System reset - first model then collection
	main.currentSystem = {};
	main.currSubSystem = {};
	
	main.partNumbers = {};
	main.current.partNumber={};
	main.currentPartNumber = {};
	

	main.system = {};
	//main.subsystem = {};

	//Function Reset - first model then collection
	main.currentFunction = {};
	main.currSubFunction = {};

	main.function  = {};
	//main.subfunction = {};

	//Active Chain - Model then collection
	main.currActStruct = {};
	main.currActChain = {};
	main.activestruct = {};
	//main.actchain = {};

	//Reset NodeType
	main.currentNodeType = {};
	main.nodetypes = angular.copy(AngelloModel.getNodeTypes());
	
	main.current = {};
	main.resultlist = [];
	
	//For all subtrees
	main.subfunction = [];
	main.actchain = [];
	main.subsystem = [];
	//reset Grid
	$scope.gridOptions1.data=[];
	main.resultlist = [];
	$scope.filteredList = [];
	
	AngelloModel.getProdRep().then(function (response) {
		main.prodrep = response.data;
		main.prodrepIndex = AngelloHelper.buildIndex(main.prodrep, 'name');
	});
	
    AngelloModel.componentAllWithNoParent().then(function (response) {
        $scope.main.component = response.data;
    });
    
    AngelloModel.partNumberAll().then(function (response) {
        $scope.main.partNumbers = response.data;
    });
    
		AngelloModel.getSystem().then(function (response) {
			$scope.main.system = response.data;
		});
	
		AngelloModel.getFunction().then(function (response) {
			$scope.main.function  = response.data;
	});

	AngelloModel.getActiveStructure().then(function (response) {
		$scope.main.activestruct = response.data;
	});
	
	AngelloModel.getMainModule().then(function (response) {
		$scope.main.mainmodule = response.data;
	});


};




$scope.downloadForm = function () {

	var fileNameToSaveAs = "response.json";
	var textToWrite = JSON.stringify(main.resultlist);

	/* Saves a text string as a blob file*/
	var ie = window.navigator.userAgent.match(/MSIE\s([\d.]+)/),
	ie11 = window.navigator.userAgent.match(/Trident\/7.0/) && navigator.userAgent.match(/rv:11/),
	ieEDGE = window.navigator.userAgent.match(/Edge/g),
	ieVer = (ie ? ie[1] : (ie11 ? 11 : (ieEDGE ? 12 : -1)));

	if (ie && ieVer < 10) {
		console.log("No blobs on IE ver<10");
		return;
	}

	var textFileAsBlob = new Blob([textToWrite], {
			type : 'text/plain'
		});

	if (ieVer > -1) {
		window.navigator.msSaveBlob(textFileAsBlob, fileNameToSaveAs);
	} else {
		var dataStr = "data:text/json;charset=utf-8," + (textToWrite);
		var dlAnchorElem = document.getElementById('download');
		dlAnchorElem.setAttribute("href", dataStr);
		dlAnchorElem.setAttribute("download", fileNameToSaveAs);
		dlAnchorElem.click();
	}

};



$scope.sortBy = function (sortBy) {
	main.resultlist = $scope.filteredList;
	$scope.columnToOrder = sortBy;

	//$Filter - Standard Service
	//main.resultlist = $filter('orderBy')($scope.main.resultlist, $scope.columnToOrder, !$scope.reverse);
	main.resultlist = $filter('orderBy')($scope.main.resultlist, compareAndExcludeNull, !$scope.reverse);

	if ($scope.reverse) {
		iconName = 'glyphicon glyphicon-chevron-up';
	} else {
		iconName = 'glyphicon glyphicon-chevron-down';
	}
	$scope.reverse = !$scope.reverse;

};

function compareAndExcludeNull(element) {
	var compareWith = $scope.columnToOrder; // in your case that's 'predicate'

	var operatorToBottom = !$scope.reverse ? '+' : '-'; // If decending then consider the null values as smallest, if ascending then consider them biggest
	var operatorToTop = !$scope.reverse ? '-' : '+';

	if (element[compareWith] == null) {
		return operatorToTop;
	} else {
		return operatorToBottom + element[compareWith];
	}
}

main.nodeTypeOptions = {
	onSelect : function (item) {
		main.setCurrNodeType3(item);
	}
};

main.prodRepOptions = {
	onSelect : function (item) {
		main.setCurrProdRep(item);
	}
};

main.prodOptions = {
	onSelect : function (item) {
		main.setCurrProd(item);
	}
};

main.prodVarOptions = {
	onSelect : function (item) {
		main.setCurrProdVar(item);
	}
};

main.prodConfOptions = {
	onSelect : function (item) {
		main.setCurrProdConf(item);
	}
};

main.systemOptions = {
	onSelect : function (item) {
		main.setCurrSystem(item);
	}
};

main.subSystemOptions = {
	onSelect : function (item) {
		main.setCurrSubSystem(item);
	}
};

main.functionOptions = {
	onSelect : function (item) {
		main.setCurrFunction(item);
	}
};

main.subFunctionOptions = {
	onSelect : function (item) {
		main.setCurrSubFunction(item);
	}
};

main.activestructOptions = {
	onSelect : function (item) {
		main.setCurrActStruct(item);
	}
};

main.actchainOptions = {
	onSelect : function (item) {
		main.setCurrActChain(item);
	}
};

main.mainModuleOptions = {
	onSelect : function (item) {
		main.setCurrMainModule(item);
	}
};

main.moduleOptions = {
	onSelect : function (item) {
		main.setCurrModule(item);
	}
};

main.subModuleOptions = {
	onSelect : function (item) {
		main.setCurrSubModule(item);
	}
};

main.componentOptions = {
	onSelect : function (item) {
		main.setCurrComponent(item);
	}
};

main.partNumberOptions = {
		onSelect : function (item) {
			main.setCurrPartNumber(item);
		}


};

});

/* Search Text in all 10 fields */
function searchUtil(item, toSearch) {
	console.log("item:" + JSON.stringify(item));
	/* Search Text in all 3 fields */
	return ((item.variable && item.variable.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.name && item.name.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.link && item.link.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.unit && item.unit.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.prodRepName && item.prodRepName.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.currentVal && item.currentVal.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.fixedVal && item.fixedVal.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.lowLimit && item.lowLimit.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.upLimit && item.upLimit.toLowerCase().indexOf(toSearch.toLowerCase()) > -1) ||
		(item.pattern && item.pattern.toLowerCase().indexOf(toSearch.toLowerCase()) > -1))
	 ? true : false;
}

//************************delegated UI calls to JAZZ Started*********************
function select() {
	  var list = document.getElementById("results");
	  if( list.length>0 && list.selectedIndex >= 0 ) { // something is selected
	    var oslcResponse = 'oslc-response:{ "oslc:results": ['
	    for (var item = 0; item < list.options.length; item++) {
	      var option = list.options[item];
	      if (option.selected) {
	        oslcResponse +=  '{"oslc:label": "' + option.text + '", "rdf:resource": "' + option.value + '"}, '
	      }
	    }    
	    oslcResponse = oslcResponse.substr(0, oslcResponse.length-2) + ']}'
	    sendResponse(oslcResponse);
	  }
	}


	function sendResponse(oslcResponse) {
		 var strResult=[];
		 strResult=(window.location.hash).split("#");
	  if (strResult[2] == 'oslc-core-windowName-1.0') {
	    // Window Name protocol in use
	    respondWithWindowName(oslcResponse);
	  } else if (strResult[2] == 'oslc-core-postMessage-1.0') {
	    // Post Message protocol in use
	    respondWithPostMessage(oslcResponse);
	  }
	}
	    
	function sendRawResponse(jsonObj) {
	  var oslcResponse = "oslc-response:" + JSON.stringify(jsonObj, null, 2);

	  if (window.location.hash == '#oslc-core-windowName-1.0') {
	      // Window Name protocol in use
	        respondWithWindowName(oslcResponse);
	  } else if (window.location.hash == '#oslc-core-postMessage-1.0') {
	      // Post Message protocol in use
	    respondWithPostMessage(oslcResponse);
	  }
	}

	function sendCancelResponse() {
	  var oslcResponse = 'oslc-response:{ "oslc:results": [ ]}';

	  if (window.location.hash == '#oslc-core-windowName-1.0') {
	      // Window Name protocol in use
	        respondWithWindowName(oslcResponse);
	  } else if (window.location.hash == '#oslc-core-postMessage-1.0') {
	      // Post Message protocol in use
	    respondWithPostMessage(oslcResponse);
	  }
	}


	function respondWithWindowName(/*string*/ response) {
	   var returnURL = window.name;
	   window.name = response;
	   window.location.href = returnURL;

	}

	function respondWithPostMessage(/*string*/ response) {
	  if( window.parent != null ) {
	    window.parent.postMessage(response, "*");
	  } else {
	    window.postMessage(response, "*");
	  }
	}

	function cancel(){
	  sendCancelResponse();
	}
//*******************delegated ui calls JAZZ ended*************************************	
	
//angular js method calling from javascript
$(function() {

  $("select").on("changed.bs.select", 
        function(e, clickedIndex, newValue, oldValue) {
      
	  scope=angular.element(document.getElementById("MainWrap")).scope();
	 // main.changeLanguage('en')
    if(this.value=='de'){	
	scope.$apply(function () {
        scope.changeLanguage('de');
    });
	}
	if(this.value=='en'){	
	scope.$apply(function () {
        scope.changeLanguage('en');
    });
	}
	
  });

});

})();