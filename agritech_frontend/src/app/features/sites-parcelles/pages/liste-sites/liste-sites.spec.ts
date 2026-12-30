import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ListeSites } from './liste-sites';

describe('ListeSites', () => {
  let component: ListeSites;
  let fixture: ComponentFixture<ListeSites>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListeSites],
    }).compileComponents();

    fixture = TestBed.createComponent(ListeSites);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
